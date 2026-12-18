package com.flivo.core.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val address: String? = null
) {
    val fullName: String
        get() = "$firstName $lastName".trim()

    /** Iniciales para el avatar cuando no hay foto (ej. "MG"). */
    val initials: String
        get() {
            val letters = listOf(firstName, lastName)
                .mapNotNull { it.trim().firstOrNull() }
            return if (letters.isEmpty()) "?" else letters.joinToString("").uppercase()
        }
}
