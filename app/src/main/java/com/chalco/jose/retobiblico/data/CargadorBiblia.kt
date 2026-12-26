package com.chalco.jose.retobiblico.data

import android.content.Context
import android.util.Log
import com.chalco.jose.retobiblico.data.local.Versiculo
import com.chalco.jose.retobiblico.data.local.VersiculoDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object CargadorBiblia {

    suspend fun poblarBaseDeDatos(context: Context, dao: VersiculoDao) {
        withContext(Dispatchers.IO) {
            try {
                // 1. Verificamos si la Biblia ya está guardada (buscamos Génesis 1:1)
                val verificacion = dao.obtenerVersiculoExacto("RV1960", "Génesis", 1, 1)

                if (verificacion == null) {
                    Log.d("CargadorBiblia", "Iniciando carga profunda de la Biblia...")

                    // 2. Leemos todo el archivo JSON a la memoria temporal
                    val jsonString = context.assets.open("rv1960.json").bufferedReader().use { it.readText() }

                    // 3. Convertimos el texto a un Objeto JSON de Android
                    val jsonObject = JSONObject(jsonString)
                    val booksArray = jsonObject.getJSONArray("books")

                    val listaVersiculos = mutableListOf<Versiculo>()

                    // 4. Capa 1: Recorremos los Libros
                    for (i in 0 until booksArray.length()) {
                        val bookObj = booksArray.getJSONObject(i)
                        val bookName = bookObj.getString("name") // Ej: "Génesis"
                        val chaptersArray = bookObj.getJSONArray("chapters")

                        // 5. Capa 2: Recorremos los Capítulos
                        for (j in 0 until chaptersArray.length()) {
                            val chapterNum = j + 1 // El índice 0 es el capítulo 1
                            val chapterObj = chaptersArray.getJSONObject(j)
                            val itemsArray = chapterObj.getJSONArray("items")

                            // 6. Capa 3: Recorremos los Ítems (Versículos y Títulos)
                            for (k in 0 until itemsArray.length()) {
                                val itemObj = itemsArray.getJSONObject(k)

                                // Solo procesamos si el ítem es un "verse" (ignoramos los "heading1")
                                if (itemObj.getString("type") == "verse") {
                                    val verseNumbers = itemObj.getJSONArray("verse_numbers")
                                    val lines = itemObj.getJSONArray("lines")

                                    if (verseNumbers.length() > 0 && lines.length() > 0) {
                                        val verseNum = verseNumbers.getInt(0)

                                        // Juntamos las líneas en caso de que sea un verso poético
                                        val textBuilder = java.lang.StringBuilder()
                                        for (l in 0 until lines.length()) {
                                            if (l > 0) textBuilder.append("\n")
                                            textBuilder.append(lines.getString(l))
                                        }

                                        // Guardamos en nuestra lista
                                        listaVersiculos.add(
                                            Versiculo(
                                                version = "RV1960",
                                                libro = bookName,
                                                capitulo = chapterNum,
                                                versiculo = verseNum,
                                                texto = textBuilder.toString()
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. Inyectamos los 31,102 versículos a la base de datos de un solo golpe
                    dao.insertarBibliaCompleta(listaVersiculos)
                    Log.d("CargadorBiblia", "¡Éxito! Se cargaron ${listaVersiculos.size} versículos.")
                } else {
                    Log.d("CargadorBiblia", "La Biblia ya estaba cargada. Omitiendo proceso.")
                }
            } catch (e: Exception) {
                Log.e("CargadorBiblia", "Error catastrófico al cargar la Biblia", e)
            }
        }
    }
}
