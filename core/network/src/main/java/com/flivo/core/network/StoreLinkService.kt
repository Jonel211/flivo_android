package com.flivo.core.network

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.util.UUID

data class TiendaDetalleQr(
    val id: String,
    val nombre: String,
    val direccion: String? = null,
    val telefono: String? = null,
    val imagenUrl: String? = null,
    val ruc: String? = null
)

data class StoreLinkResult(
    val msg: String,
    val tienda: TiendaDetalleQr?,
    val yaVinculado: Boolean
)

class StoreLinkService(
    private val apiClient: ApiClient
) {
    private val uuidRegex = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

    /** Extrae y valida un UUID v4 desde un texto o URL. */
    fun extractToken(rawString: String): String? {
        val trimmed = rawString.trim()
        runCatching { UUID.fromString(trimmed) }.getOrNull()?.let {
            return it.toString().lowercase()
        }
        val match = uuidRegex.find(trimmed) ?: return null
        return runCatching { UUID.fromString(match.value) }.getOrNull()?.toString()?.lowercase()
    }

    suspend fun fetchStoreInfo(token: String): Pair<TiendaDetalleQr, Boolean> {
        val tokenUuid = extractToken(token)
            ?: throw ApiError.HttpError(400, "El código QR no contiene un token de tienda válido.")

        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/tienda-qr/$tokenUuid",
            method = "GET"
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val tiendaObj = root["tienda"]?.asObjOrNull() ?: throw ApiError.DecodingError
            val tienda = parseTiendaDetalle(tiendaObj)
            val yaVinculado = root.boolOrNull("ya_vinculado", "yaVinculado") ?: false
            tienda to yaVinculado
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }

    suspend fun linkStore(token: String): StoreLinkResult {
        val tokenUuid = extractToken(token)
            ?: throw ApiError.HttpError(400, "El código QR escaneado no contiene un token válido de tienda.")

        val body = buildJsonObject { put("token", tokenUuid) }
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/vincular-tienda",
            method = "POST",
            jsonBody = apiClient.json.encodeToString(body)
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val msg = root.str("msg") ?: "¡Te has vinculado exitosamente!"
            val yaVinculado = root.boolOrNull("ya_vinculado", "yaVinculado") ?: false
            val tienda = root["tienda"]?.asObjOrNull()?.let { parseTiendaDetalle(it) }
            StoreLinkResult(msg = msg, tienda = tienda, yaVinculado = yaVinculado)
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }

    private fun parseTiendaDetalle(obj: kotlinx.serialization.json.JsonObject): TiendaDetalleQr {
        return TiendaDetalleQr(
            id = obj.str("id").orEmpty(),
            nombre = obj.str("nombre") ?: "Tienda",
            direccion = obj.str("direccion"),
            telefono = obj.str("telefono"),
            imagenUrl = obj.str("imagen_url", "imagenUrl")?.trim()?.ifEmpty { null },
            ruc = obj.str("ruc")
        )
    }
}
