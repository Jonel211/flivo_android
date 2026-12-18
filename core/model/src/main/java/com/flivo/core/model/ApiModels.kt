package com.flivo.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val msg: String,
    val token: String,
    val usuario: UserApi
)

@Serializable
data class UserApi(
    val id: String,
    val nombre: String,
    val telefono: String,
    val rol: String,
    @SerialName("tienda_id")
    val tiendaId: String? = null
)
