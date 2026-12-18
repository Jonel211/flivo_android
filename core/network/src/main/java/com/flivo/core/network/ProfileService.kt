package com.flivo.core.network

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

data class ClientProfileData(
    val id: String,
    val telefono: String,
    val nombres: String,
    val apellidos: String,
    val direccion: String?,
    val fotoPerfilUrl: String?
)

class ProfileService(
    private val apiClient: ApiClient
) {
    suspend fun getProfile(): ClientProfileData {
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/mi-perfil",
            method = "GET"
        )
        return parseClientProfile(raw)
    }

    suspend fun updateProfile(
        nombres: String,
        apellidos: String,
        direccion: String? = null
    ): ClientProfileData {
        val body = buildJsonObject {
            put("nombres", nombres)
            put("apellidos", apellidos)
            if (direccion != null) {
                put("direccion", direccion)
            }
        }
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/mi-perfil",
            method = "PUT",
            jsonBody = apiClient.json.encodeToString(body)
        )
        return parseClientProfile(raw)
    }

    suspend fun uploadAvatar(jpegBytes: ByteArray): String {
        val raw = apiClient.uploadMultipart(
            endpoint = "/app-cliente/mi-perfil/foto",
            method = "PATCH",
            fileData = jpegBytes,
            fieldName = "foto",
            fileName = "avatar.jpg",
            mimeType = "image/jpeg"
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            root.str("fotoPerfilUrl", "foto_perfil_url").orEmpty()
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String) {
        val body = buildJsonObject {
            put("currentPassword", currentPassword)
            put("newPassword", newPassword)
        }
        apiClient.requestRaw(
            endpoint = "/app-cliente/cambiar-password",
            method = "PUT",
            jsonBody = apiClient.json.encodeToString(body)
        )
    }

    private fun parseClientProfile(raw: String): ClientProfileData {
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val cliente = root["cliente"]?.asObjOrNull() ?: throw ApiError.DecodingError
            ClientProfileData(
                id = cliente.str("id").orEmpty(),
                telefono = cliente.str("telefono").orEmpty(),
                nombres = cliente.str("nombres").orEmpty(),
                apellidos = cliente.str("apellidos").orEmpty(),
                direccion = cliente.str("direccion"),
                fotoPerfilUrl = cliente.str("fotoPerfilUrl", "foto_perfil_url")
            )
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }
}
