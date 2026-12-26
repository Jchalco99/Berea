package com.chalco.jose.retobiblico.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "versiculos")
data class Versiculo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val version: String,
    val libro: String,
    val capitulo: Int,
    val versiculo: Int,
    val texto: String
)
