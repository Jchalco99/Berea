package com.chalco.jose.berea.data

import com.chalco.jose.berea.data.local.CategoriaPregunta
import com.chalco.jose.berea.data.local.Pregunta
import com.chalco.jose.berea.data.local.PreguntaDao
import com.chalco.jose.berea.data.local.VolumenLocal
import com.chalco.jose.berea.data.local.VolumenLocalDao
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class VolumenCatalogo(
    val volumenId: Int,
    val titulo: String,
    val descripcion: String,
    val versionRemota: Int?,
    val versionLocal: Int?,
    val totalPreguntas: Int
) {
    val estaDescargado: Boolean
        get() = versionLocal != null

    val tieneActualizacion: Boolean
        get() = versionLocal != null && versionRemota != null && versionRemota > versionLocal
}

data class CatalogoResultado(
    val volumenes: List<VolumenCatalogo>,
    val sinConexion: Boolean
)

class PreguntaRepository(
    private val firestore: FirebaseFirestore,
    private val preguntaDao: PreguntaDao,
    private val volumenLocalDao: VolumenLocalDao
) {

    suspend fun obtenerCatalogoVolumenes(): CatalogoResultado = withContext(Dispatchers.IO) {
        val locales = volumenLocalDao.obtenerTodos().associateBy { it.volumenId }

        try {
            val snapshot = firestore.collection("volumenes")
                .whereEqualTo("disponible", true)
                .get()
                .awaitResult()

            val combinados = mutableMapOf<Int, VolumenCatalogo>()

            for (doc in snapshot.documents) {
                val volumenId = doc.getLong("volumenId")?.toInt() ?: doc.id.toIntOrNull() ?: continue
                val local = locales[volumenId]
                val titulo = doc.getString("titulo") ?: local?.titulo ?: "Volumen $volumenId"
                val descripcion = doc.getString("descripcion").orEmpty()
                val versionRemota = doc.getLong("version")?.toInt()
                val totalPreguntas = doc.getLong("totalPreguntas")?.toInt() ?: local?.totalPreguntas ?: 0

                combinados[volumenId] = VolumenCatalogo(
                    volumenId = volumenId,
                    titulo = titulo,
                    descripcion = descripcion,
                    versionRemota = versionRemota,
                    versionLocal = local?.versionDescargada,
                    totalPreguntas = totalPreguntas
                )
            }

            // Conservamos cualquier volumen ya descargado aunque no esté listado remotamente
            for ((volumenId, local) in locales) {
                if (volumenId !in combinados) {
                    combinados[volumenId] = VolumenCatalogo(
                        volumenId = volumenId,
                        titulo = local.titulo,
                        descripcion = "${local.totalPreguntas} preguntas guardadas offline",
                        versionRemota = null,
                        versionLocal = local.versionDescargada,
                        totalPreguntas = local.totalPreguntas
                    )
                }
            }

            CatalogoResultado(
                volumenes = combinados.values.sortedBy { it.volumenId },
                sinConexion = false
            )
        } catch (_: Exception) {
            val soloLocales = locales.values
                .sortedBy { it.volumenId }
                .map { local ->
                    VolumenCatalogo(
                        volumenId = local.volumenId,
                        titulo = local.titulo,
                        descripcion = "${local.totalPreguntas} preguntas guardadas offline",
                        versionRemota = null,
                        versionLocal = local.versionDescargada,
                        totalPreguntas = local.totalPreguntas
                    )
                }

            CatalogoResultado(
                volumenes = soloLocales,
                sinConexion = true
            )
        }
    }

    suspend fun descargarVolumen(
        volumenId: Int,
        tituloFallback: String? = null
    ): VolumenLocal = withContext(Dispatchers.IO) {
        val doc = firestore.collection("paquetes")
            .document(volumenId.toString())
            .get()
            .awaitResult()

        if (!doc.exists()) {
            throw IllegalStateException("No se encontró el paquete para el Volumen $volumenId.")
        }

        val version = doc.getLong("version")?.toInt() ?: 1

        @Suppress("UNCHECKED_CAST")
        val rawPreguntas = doc.get("preguntas") as? List<Map<String, Any?>>
            ?: throw IllegalStateException("El paquete del Volumen $volumenId no contiene preguntas.")

        if (rawPreguntas.isEmpty()) {
            throw IllegalStateException("El paquete del Volumen $volumenId está vacío.")
        }

        val listaPreguntas = rawPreguntas.mapIndexed { index, item ->
            val remoteId = (item["remoteId"] as? String)?.takeIf { it.isNotBlank() }
                ?: "v${volumenId}_p${index + 1}"
            val textoPregunta = item["textoPregunta"] as? String
                ?: throw IllegalStateException("Pregunta '$remoteId' sin texto.")
            val respuestaCorrecta = item["respuestaCorrecta"] as? String
                ?: throw IllegalStateException("Pregunta '$remoteId' sin respuesta correcta.")
            val numeroTarjeta = (item["numeroTarjeta"] as? Number)?.toInt() ?: 1
            val volumen = (item["volumen"] as? Number)?.toInt() ?: volumenId
            val categoria = (item["categoria"] as? String)
                ?.let { CategoriaPregunta.desdeClave(it).clave }
                ?: CategoriaPregunta.PERSONAJE.clave
            val claveRespuesta = (item["claveRespuesta"] as? String)
                ?.takeIf { it.isNotBlank() }
                ?: normalizarClaveRespuesta(respuestaCorrecta)
            val referenciaBiblica = item["referenciaBiblica"] as? String
            val explicacionAdicional = item["explicacionAdicional"] as? String
            val nombreImagen = item["nombreImagen"] as? String

            Pregunta(
                remoteId = remoteId,
                textoPregunta = textoPregunta,
                respuestaCorrecta = respuestaCorrecta,
                categoria = categoria,
                claveRespuesta = claveRespuesta,
                volumen = volumen,
                numeroTarjeta = numeroTarjeta,
                referenciaBiblica = referenciaBiblica,
                explicacionAdicional = explicacionAdicional,
                nombreImagen = nombreImagen
            )
        }

        val titulo = tituloFallback?.takeIf { it.isNotBlank() } ?: "Volumen $volumenId"
        val volumenLocal = VolumenLocal(
            volumenId = volumenId,
            titulo = titulo,
            versionDescargada = version,
            totalPreguntas = listaPreguntas.size,
            descargadoEn = System.currentTimeMillis()
        )

        preguntaDao.reemplazarVolumen(volumenId, listaPreguntas)
        volumenLocalDao.guardar(volumenLocal)
        volumenLocal
    }

    suspend fun obtenerPreguntasLocales(volumenId: Int): List<Pregunta> = withContext(Dispatchers.IO) {
        preguntaDao.obtenerPreguntasPorVolumen(volumenId)
    }
}
