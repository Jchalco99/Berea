package com.chalco.jose.retobiblico.data.local

enum class CategoriaPregunta(
    val clave: String,
    val etiqueta: String,
    val padre: String? = null
) {
    APOSTOL("apostol", "Apóstoles y discípulos", padre = "personaje"),
    REY("rey", "Reyes y gobernantes", padre = "personaje"),
    PROFETA("profeta", "Profetas y jueces", padre = "personaje"),
    SACERDOTE("sacerdote", "Sacerdotes y levitas", padre = "personaje"),
    MUJER_BIBLICA("mujer_biblica", "Mujeres bíblicas", padre = "personaje"),
    PERSONAJE("personaje", "Otros personajes y pueblos"),
    LUGAR("lugar", "Lugares, montes y mares"),
    NUMERO("numero", "Números, edades y tiempos"),
    OBJETO_SIMBOLO("objeto_simbolo", "Objetos, animales y símbolos"),
    LIBRO_CITA("libro_cita", "Libros y estructura bíblica"),
    EVENTO_ACCION("evento_accion", "Eventos, milagros y acciones"),
    FRASE_ENSENANZA("frase_ensenanza", "Frases, significados y enseñanzas");

    companion object {
        fun desdeClave(clave: String?): CategoriaPregunta =
            entries.firstOrNull { it.clave == clave } ?: PERSONAJE
    }
}
