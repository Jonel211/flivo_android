package com.flivo.core.network

sealed class ApiError(override val message: String) : Exception(message) {
    data object InvalidUrl : ApiError("La dirección del servidor es incorrecta.")
    data object InvalidResponse : ApiError("No se pudo conectar con el servidor. Intenta de nuevo.")
    data object DecodingError : ApiError("Hubo un problema al leer los datos del servidor.")
    data class ServerError(override val message: String) : ApiError(message)
    data class HttpError(val status: Int, override val message: String) : ApiError(message)
}
