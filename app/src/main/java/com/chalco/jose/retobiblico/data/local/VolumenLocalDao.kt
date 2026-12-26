package com.chalco.jose.retobiblico.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface VolumenLocalDao {
    @Query("SELECT * FROM volumenes_locales ORDER BY volumenId ASC")
    fun obtenerTodos(): List<VolumenLocal>

    @Query("SELECT * FROM volumenes_locales WHERE volumenId = :volumenId LIMIT 1")
    fun obtenerPorId(volumenId: Int): VolumenLocal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun guardar(volumen: VolumenLocal)
}
