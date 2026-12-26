package com.chalco.jose.retobiblico.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface PreguntaDao {
    @Query("SELECT * FROM preguntas WHERE volumen = :volumen")
    fun obtenerPreguntasPorVolumen(volumen: Int): List<Pregunta>

    @Query("SELECT * FROM preguntas")
    fun obtenerTodasLasPreguntas(): List<Pregunta>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarPreguntas(preguntas: List<Pregunta>)

    @Query("DELETE FROM preguntas WHERE volumen = :volumen")
    fun eliminarPreguntasPorVolumen(volumen: Int)

    @Transaction
    fun reemplazarVolumen(volumen: Int, preguntas: List<Pregunta>) {
        eliminarPreguntasPorVolumen(volumen)
        insertarPreguntas(preguntas)
    }
}
