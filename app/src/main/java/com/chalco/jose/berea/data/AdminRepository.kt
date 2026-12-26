package com.chalco.jose.berea.data

import com.chalco.jose.berea.data.local.CategoriaPregunta
import com.chalco.jose.berea.data.local.Pregunta
import com.chalco.jose.berea.data.local.PreguntaDao
import com.chalco.jose.berea.data.local.VolumenLocal
import com.chalco.jose.berea.data.local.VolumenLocalDao
import com.chalco.jose.berea.data.model.Sugerencia
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import kotlin.math.max

class AdminRepository(
    private val firestore: FirebaseFirestore,
    private val preguntaDao: PreguntaDao,
    private val volumenLocalDao: VolumenLocalDao
) {
    private val coleccionSugerencias = firestore.collection("sugerencias")
    private val coleccionPaquetes = firestore.collection("paquetes")
    private val coleccionVolumenes = firestore.collection("volumenes")

    suspend fun enviarSugerencia(sugerencia: Sugerencia) = withContext(Dispatchers.IO) {
        val docRef = coleccionSugerencias.document()
        docRef.set(
            mapOf(
                "uid" to sugerencia.uid,
                "nombreUsuario" to sugerencia.nombreUsuario.take(100),
                "volumenId" to sugerencia.volumenId,
                "numeroTarjeta" to sugerencia.numeroTarjeta,
                "remoteId" to sugerencia.remoteId.take(100),
                "tipo" to sugerencia.tipo.take(60),
                "textoActual" to sugerencia.textoActual.take(2000),
                "propuesta" to sugerencia.propuesta.trim().take(2000),
                "estado" to "pendiente",
                "creadoEn" to System.currentTimeMillis()
            )
        ).awaitResult()
    }

    fun observarSugerenciasPendientes(): Flow<List<Sugerencia>> = callbackFlow {
        val registration = coleccionSugerencias
            .whereEqualTo("estado", "pendiente")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val lista = snapshot?.documents
                    ?.map { it.aSugerencia() }
                    ?.sortedByDescending { it.creadoEn }
                    ?: emptyList()
                trySend(lista)
            }
        awaitClose { registration.remove() }
    }

    suspend fun actualizarEstadoSugerencia(
        sugerenciaId: String,
        nuevoEstado: String,
        revisadoPor: String
    ) = withContext(Dispatchers.IO) {
        coleccionSugerencias.document(sugerenciaId)
            .update(
                mapOf(
                    "estado" to nuevoEstado,
                    "revisadoPor" to revisadoPor,
                    "revisadoEn" to System.currentTimeMillis()
                )
            )
            .awaitResult()
    }

    suspend fun obtenerPreguntasRemotasDeVolumen(volumenId: Int): Pair<Int, List<Pregunta>> =
        withContext(Dispatchers.IO) {
            val doc = coleccionPaquetes.document(volumenId.toString()).get().awaitResult()
            if (!doc.exists()) {
                throw IllegalStateException("No existe el paquete del Volumen $volumenId en Firestore.")
            }
            val version = doc.getLong("version")?.toInt() ?: 1

            @Suppress("UNCHECKED_CAST")
            val rawPreguntas = doc.get("preguntas") as? List<Map<String, Any?>>
                ?: throw IllegalStateException("El paquete del Volumen $volumenId no tiene preguntas.")

            val preguntas = rawPreguntas.mapIndexed { index, item ->
                val remoteId = (item["remoteId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: "v${volumenId}_p${index + 1}"
                val textoPregunta = item["textoPregunta"] as? String ?: ""
                val respuestaCorrecta = item["respuestaCorrecta"] as? String ?: ""
                val categoria = (item["categoria"] as? String)
                    ?.let { CategoriaPregunta.desdeClave(it).clave }
                    ?: CategoriaPregunta.PERSONAJE.clave
                val claveRespuesta = (item["claveRespuesta"] as? String)
                    ?.takeIf { it.isNotBlank() }
                    ?: normalizarClaveRespuesta(respuestaCorrecta)
                val numeroTarjeta = (item["numeroTarjeta"] as? Number)?.toInt() ?: 1
                val volumen = (item["volumen"] as? Number)?.toInt() ?: volumenId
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

            version to preguntas
        }

    /**
     * Actualiza una pregunta dentro de `paquetes/{volumenId}`, incrementa la versión en
     * `paquetes/{volumenId}` y `volumenes/{volumenId}` de forma atómica, opcionalmente marca
     * la sugerencia como aprobada y sincroniza Room si el volumen está descargado localmente.
     */
    suspend fun guardarEdicionPreguntaYSubirVersion(
        volumenId: Int,
        preguntaEditada: Pregunta,
        sugerenciaIdAAprobar: String? = null,
        adminUid: String? = null
    ): Int = withContext(Dispatchers.IO) {
        val docPaqueteRef = coleccionPaquetes.document(volumenId.toString())
        val docVolumenRef = coleccionVolumenes.document(volumenId.toString())

        val docPaquete = docPaqueteRef.get().awaitResult()
        if (!docPaquete.exists()) {
            throw IllegalStateException("No se encontró el paquete del Volumen $volumenId.")
        }
        val docVolumen = docVolumenRef.get().awaitResult()

        val versionPaquete = docPaquete.getLong("version")?.toInt() ?: 1
        val versionVolumen = docVolumen.getLong("version")?.toInt() ?: 1
        val nuevaVersion = max(versionPaquete, versionVolumen) + 1

        @Suppress("UNCHECKED_CAST")
        val rawPreguntas = (docPaquete.get("preguntas") as? List<Map<String, Any?>>)?.toMutableList()
            ?: throw IllegalStateException("El paquete del Volumen $volumenId no tiene una lista válida.")

        val idx = rawPreguntas.indexOfFirst { (it["remoteId"] as? String) == preguntaEditada.remoteId }
        if (idx == -1) {
            throw IllegalStateException("No se encontró la pregunta '${preguntaEditada.remoteId}' en el Volumen $volumenId.")
        }

        val claveFinal = preguntaEditada.claveRespuesta.trim()
            .ifBlank { normalizarClaveRespuesta(preguntaEditada.respuestaCorrecta) }
        val categoriaFinal = CategoriaPregunta.desdeClave(preguntaEditada.categoria).clave

        rawPreguntas[idx] = linkedMapOf(
            "remoteId" to preguntaEditada.remoteId,
            "volumen" to preguntaEditada.volumen,
            "numeroTarjeta" to preguntaEditada.numeroTarjeta,
            "textoPregunta" to preguntaEditada.textoPregunta.trim(),
            "respuestaCorrecta" to preguntaEditada.respuestaCorrecta.trim(),
            "categoria" to categoriaFinal,
            "claveRespuesta" to claveFinal,
            "referenciaBiblica" to preguntaEditada.referenciaBiblica?.trim()?.takeIf { it.isNotBlank() },
            "explicacionAdicional" to preguntaEditada.explicacionAdicional?.trim()?.takeIf { it.isNotBlank() },
            "nombreImagen" to preguntaEditada.nombreImagen?.trim()?.takeIf { it.isNotBlank() }
        )

        val batch = firestore.batch()
        batch.update(
            docPaqueteRef,
            mapOf(
                "preguntas" to rawPreguntas,
                "version" to nuevaVersion
            )
        )
        if (docVolumen.exists()) {
            batch.update(
                docVolumenRef,
                mapOf(
                    "version" to nuevaVersion,
                    "totalPreguntas" to rawPreguntas.size
                )
            )
        }
        if (!sugerenciaIdAAprobar.isNullOrBlank()) {
            val sugRef = coleccionSugerencias.document(sugerenciaIdAAprobar)
            batch.update(
                sugRef,
                mapOf(
                    "estado" to "aprobada",
                    "revisadoPor" to (adminUid ?: ""),
                    "revisadoEn" to System.currentTimeMillis()
                )
            )
        }
        batch.commit().awaitResult()

        // Sincronizar copia local en Room si este volumen ya fue descargado en el dispositivo
        val local = volumenLocalDao.obtenerPorId(volumenId)
        if (local != null) {
            val preguntasActualizadas = rawPreguntas.mapIndexed { index, item ->
                val respuesta = item["respuestaCorrecta"] as? String ?: ""
                Pregunta(
                    remoteId = (item["remoteId"] as? String) ?: "v${volumenId}_p${index + 1}",
                    textoPregunta = item["textoPregunta"] as? String ?: "",
                    respuestaCorrecta = respuesta,
                    categoria = (item["categoria"] as? String)
                        ?.let { CategoriaPregunta.desdeClave(it).clave }
                        ?: CategoriaPregunta.PERSONAJE.clave,
                    claveRespuesta = (item["claveRespuesta"] as? String)
                        ?.takeIf { it.isNotBlank() }
                        ?: normalizarClaveRespuesta(respuesta),
                    volumen = (item["volumen"] as? Number)?.toInt() ?: volumenId,
                    numeroTarjeta = (item["numeroTarjeta"] as? Number)?.toInt() ?: 1,
                    referenciaBiblica = item["referenciaBiblica"] as? String,
                    explicacionAdicional = item["explicacionAdicional"] as? String,
                    nombreImagen = item["nombreImagen"] as? String
                )
            }
            preguntaDao.reemplazarVolumen(volumenId, preguntasActualizadas)
            volumenLocalDao.guardar(
                VolumenLocal(
                    volumenId = local.volumenId,
                    titulo = local.titulo,
                    versionDescargada = nuevaVersion,
                    totalPreguntas = preguntasActualizadas.size,
                    descargadoEn = System.currentTimeMillis()
                )
            )
        }

        nuevaVersion
    }

    private fun DocumentSnapshot.aSugerencia(): Sugerencia = Sugerencia(
        id = id,
        uid = getString("uid").orEmpty(),
        nombreUsuario = getString("nombreUsuario").orEmpty().ifBlank { "Usuario" },
        volumenId = getLong("volumenId")?.toInt() ?: 1,
        numeroTarjeta = getLong("numeroTarjeta")?.toInt() ?: 1,
        remoteId = getString("remoteId").orEmpty(),
        tipo = getString("tipo").orEmpty().ifBlank { "correccion" },
        textoActual = getString("textoActual").orEmpty(),
        propuesta = getString("propuesta").orEmpty(),
        estado = getString("estado").orEmpty().ifBlank { "pendiente" },
        creadoEn = getLong("creadoEn") ?: 0L
    )
}
