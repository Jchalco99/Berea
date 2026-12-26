package com.chalco.jose.retobiblico.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "volumenes_locales")
data class VolumenLocal(
    @PrimaryKey
    val volumenId: Int,
    val titulo: String,
    val versionDescargada: Int,
    val totalPreguntas: Int,
    val descargadoEn: Long
)
