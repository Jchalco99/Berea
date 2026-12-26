package com.chalco.jose.retobiblico.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Pregunta::class, Versiculo::class, VolumenLocal::class],
    version = 1,
    exportSchema = false
)
abstract class RetoBiblicoDatabase : RoomDatabase() {
    abstract fun preguntaDao(): PreguntaDao
    abstract fun versiculoDao(): VersiculoDao
    abstract fun volumenLocalDao(): VolumenLocalDao
}
