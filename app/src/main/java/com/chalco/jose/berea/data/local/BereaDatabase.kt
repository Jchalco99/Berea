package com.chalco.jose.berea.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Pregunta::class, Versiculo::class, VolumenLocal::class],
    version = 1,
    exportSchema = false
)
abstract class BereaDatabase : RoomDatabase() {
    abstract fun preguntaDao(): PreguntaDao
    abstract fun versiculoDao(): VersiculoDao
    abstract fun volumenLocalDao(): VolumenLocalDao
}
