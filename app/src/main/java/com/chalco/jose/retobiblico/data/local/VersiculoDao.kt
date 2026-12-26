package com.chalco.jose.retobiblico.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VersiculoDao {
    @Query("SELECT * FROM versiculos WHERE version = :versionBiblia AND libro = :nombreLibro AND capitulo = :numCapitulo")
    fun obtenerCapitulo(versionBiblia: String, nombreLibro: String, numCapitulo: Int): List<Versiculo>

    @Query("SELECT * FROM versiculos WHERE version = :versionBiblia AND libro = :nombreLibro AND capitulo = :numCapitulo AND versiculo = :numVersiculo LIMIT 1")
    fun obtenerVersiculoExacto(versionBiblia: String, nombreLibro: String, numCapitulo: Int, numVersiculo: Int): Versiculo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarBibliaCompleta(versiculos: List<Versiculo>)
}