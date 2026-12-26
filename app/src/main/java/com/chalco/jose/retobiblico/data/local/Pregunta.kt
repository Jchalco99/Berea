package com.chalco.jose.retobiblico.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preguntas")
data class Pregunta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val remoteId: String,

    val textoPregunta: String,
    val respuestaCorrecta: String,
    val categoria: String = CategoriaPregunta.PERSONAJE.clave,
    val claveRespuesta: String = "",

    val volumen: Int,
    val numeroTarjeta: Int,

    val referenciaBiblica: String?,
    val explicacionAdicional: String?,
    val nombreImagen: String?
)
