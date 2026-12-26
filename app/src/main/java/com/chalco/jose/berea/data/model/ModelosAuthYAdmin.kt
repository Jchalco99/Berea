package com.chalco.jose.berea.data.model

data class UsuarioPerfil(
    val uid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: String = "usuario",
    val avatar: String = "bereano.webp",
    val estrellas: Int = 0,
    val puntaje: Int = 0,
    val racha: Int = 0,
    val progresoVolumenes: Map<String, Int> = emptyMap()
) {
    val esAdmin: Boolean
        get() = rol == "admin"
}

data class Sugerencia(
    val id: String = "",
    val uid: String = "",
    val nombreUsuario: String = "",
    val volumenId: Int = 1,
    val numeroTarjeta: Int = 1,
    val remoteId: String = "",
    val tipo: String = "correccion_respuesta",
    val textoActual: String = "",
    val propuesta: String = "",
    val estado: String = "pendiente",
    val creadoEn: Long = 0L
)

data class AppConfig(
    val pistaBiblicaHabilitada: Boolean = true
)
