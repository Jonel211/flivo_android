package com.flivo.core.network

import android.util.Base64
import com.flivo.core.model.LoginResponse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

data class PreRegistroResponse(
    val encontrado: Boolean,
    val yaRegistrado: Boolean? = null,
    val nombres: String? = null,
    val apellidos: String? = null,
    val direccion: String? = null
)

class AuthService(
    private val apiClient: ApiClient
) {
    private val sessionStorage = apiClient.sessionStorage
    private val refreshMutex = Mutex()
    private var inFlightRefresh: CompletableDeferred<Boolean>? = null

    init {
        apiClient.onUnauthorizedRefresh = { refreshSession() }
    }

    suspend fun login(identificador: String, password: String, rol: String): LoginResponse {
        val body = buildJsonObject {
            put("identificador", identificador)
            put("password", password)
            put("rol", rol)
        }
        val raw = apiClient.requestRaw(
            endpoint = "/auth/login",
            method = "POST",
            jsonBody = apiClient.json.encodeToString(body),
            requiresAuth = false
        )
        val response = try {
            apiClient.json.decodeFromString<LoginResponse>(raw)
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }

        if (rol == "cliente") {
            sessionStorage.saveCredentials(identificador, password)
        }

        sessionStorage.authToken = response.token
        sessionStorage.userId = response.usuario.id
        sessionStorage.userRole = response.usuario.rol

        val parts = response.usuario.nombre.split(" ")
        sessionStorage.firstName = parts.firstOrNull().orEmpty()
        sessionStorage.lastName = parts.drop(1).joinToString(" ")
        sessionStorage.phone = response.usuario.telefono

        return response
    }

    suspend fun restoreSession(): Boolean {
        val token = sessionStorage.authToken
        if (!token.isNullOrEmpty() &&
            sessionStorage.userRole == "cliente" &&
            !sessionStorage.userId.isNullOrEmpty() &&
            isTokenValid(token)
        ) {
            return true
        }
        if (sessionStorage.loadCredentials() == null) return false
        val refreshed = refreshSession()
        return refreshed || sessionStorage.loadCredentials() != null
    }

    suspend fun refreshSession(): Boolean {
        val existing = refreshMutex.withLock {
            inFlightRefresh?.let { return@withLock it to false }
            val created = CompletableDeferred<Boolean>()
            inFlightRefresh = created
            created to true
        }
        val deferred = existing.first
        val isOwner = existing.second
        if (!isOwner) return deferred.await()

        val result = try {
            val creds = sessionStorage.loadCredentials()
            if (creds == null) {
                false
            } else {
                login(identificador = creds.first, password = creds.second, rol = "cliente")
                true
            }
        } catch (_: Exception) {
            false
        }
        deferred.complete(result)
        refreshMutex.withLock {
            inFlightRefresh = null
        }
        return result
    }

    suspend fun preRegistro(telefono: String): PreRegistroResponse {
        val raw = apiClient.requestRaw(
            endpoint = "/auth/register/cliente/consulta?telefono=$telefono",
            method = "GET",
            requiresAuth = false
        )
        return try {
            val obj = apiClient.json.parseToJsonElement(raw).jsonObject
            PreRegistroResponse(
                encontrado = obj.boolOrNull("encontrado") ?: false,
                yaRegistrado = obj.boolOrNull("yaRegistrado", "ya_registrado"),
                nombres = obj.str("nombres"),
                apellidos = obj.str("apellidos"),
                direccion = obj.str("direccion")
            )
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }

    suspend fun registro(
        telefono: String,
        password: String,
        direccion: String,
        nombres: String? = null,
        apellidos: String? = null,
        qrCode: String? = null
    ) {
        val body = buildJsonObject {
            put("telefono", telefono)
            put("password", password)
            put("direccion", direccion.trim())
            if (qrCode != null) {
                val token = extractQueryToken(qrCode) ?: qrCode
                put("nombres", nombres?.trim().orEmpty())
                put("apellidos", apellidos?.trim().orEmpty())
                put("token", token)
            }
        }
        apiClient.requestRaw(
            endpoint = "/auth/register/cliente",
            method = "POST",
            jsonBody = apiClient.json.encodeToString(body),
            requiresAuth = false
        )
    }

    fun logout() {
        inFlightRefresh?.cancel()
        inFlightRefresh = null
        sessionStorage.clearSession()
    }

    fun isLoggedIn(): Boolean = !sessionStorage.authToken.isNullOrEmpty()

    private fun extractQueryToken(qrCode: String): String? {
        val idx = qrCode.indexOf("token=")
        if (idx == -1) return null
        return qrCode.substring(idx + 6).substringBefore("&").ifEmpty { null }
    }

    private fun isTokenValid(token: String): Boolean {
        val parts = token.split(".")
        if (parts.size != 3) return false
        return try {
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            val jsonObj = apiClient.json.parseToJsonElement(String(payloadBytes)).jsonObject
            val exp = jsonObj.money("exp")
            val nowSec = System.currentTimeMillis() / 1000.0
            exp > nowSec + 60.0
        } catch (_: Exception) {
            false
        }
    }
}
