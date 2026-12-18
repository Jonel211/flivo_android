package com.flivo.core.model

import java.util.UUID

data class Store(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val date: String,
    val used: Double,
    val limit: Double,
    val imagenUrl: String? = null
) {
    /** Nombre sin el prefijo "Tienda - " (ej. "Juancito"). */
    val shortName: String
        get() = name.replace("Tienda - ", "")
}
