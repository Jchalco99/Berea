package com.chalco.jose.retobiblico.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PreguntaDao {
    @Query("SELECT * FROM preguntas WHERE volumen = :volumen")
    fun obtenerPreguntasPorVolumen(volumen: Int): List<Pregunta>

    @Query("SELECT * FROM preguntas")
    fun obtenerTodasLasPreguntas(): List<Pregunta>

    @Insert
    fun insertarPreguntas(preguntas: List<Pregunta>)
}
