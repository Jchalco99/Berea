package com.chalco.jose.retobiblico.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preguntas")
data class Pregunta (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val textoPregunta: String,
    val respuestaCorrecta: String,

    val respuestaIncorrecta1: String,
    val respuestaIncorrecta2: String,
    val respuestaIncorrecta3: String,

    val volumen: Int,
    val numeroTarjeta: Int,

    val referenciaBiblica: String?,
    val explicacionAdicional: String?,
    val nombreImagen: String?
)
