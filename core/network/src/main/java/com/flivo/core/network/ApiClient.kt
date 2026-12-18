package com.flivo.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiClient(
    val sessionStorage: SessionStorage
) {
    val baseUrl: String = "https://fiamas-tiendas.onrender.com/api"

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    internal var onUnauthorizedRefresh: (suspend () -> Boolean)? = null

    suspend fun requestRaw(
        endpoint: String,
        method: String = "GET",
        jsonBody: String? = null,
        requiresAuth: Boolean = true,
        retryOnUnauthorized: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val fullUrl = "$baseUrl$endpoint"
        val requestBuilder = Request.Builder()
            .url(fullUrl)
            .header("Content-Type", "application/json")
            .header("Cache-Control", "no-cache")

        if (requiresAuth) {
            val token = sessionStorage.authToken
            if (!token.isNullOrEmpty()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val body = jsonBody?.toRequestBody("application/json; charset=utf-8".toMediaType())
        when (method.uppercase()) {
            "GET" -> requestBuilder.get()
            "POST" -> requestBuilder.post(body ?: "".toRequestBody("application/json".toMediaType()))
            "PUT" -> requestBuilder.put(body ?: "".toRequestBody("application/json".toMediaType()))
            "PATCH" -> requestBuilder.patch(body ?: "".toRequestBody("application/json".toMediaType()))
            "DELETE" -> if (body != null) requestBuilder.delete(body) else requestBuilder.delete()
            else -> requestBuilder.method(method, body)
        }

        val response = try {
            client.newCall(requestBuilder.build()).execute()
        } catch (e: IOException) {
            throw e
        }

        response.use { res ->
            val responseBody = res.body?.string().orEmpty()
            if (res.code in 200..299) {
                return@withContext responseBody
            }

            if (res.code == 401 && requiresAuth && retryOnUnauthorized) {
                val refreshed = onUnauthorizedRefresh?.invoke() ?: false
                if (refreshed) {
                    return@withContext requestRaw(
                        endpoint = endpoint,
                        method = method,
                        jsonBody = jsonBody,
                        requiresAuth = true,
                        retryOnUnauthorized = false
                    )
                }
            }

            if (res.code == 429) {
                throw ApiError.HttpError(429, "Demasiadas solicitudes. Espera un minuto y vuelve a intentarlo.")
            }

            val parsedError = extractErrorMessage(responseBody)
            if (parsedError != null) {
                throw ApiError.HttpError(res.code, parsedError)
            }
            throw ApiError.HttpError(res.code, "Error del servidor: ${res.code}")
        }
    }

    suspend fun uploadMultipart(
        endpoint: String,
        method: String = "PATCH",
        fileData: ByteArray,
        fieldName: String = "foto",
        fileName: String = "avatar.jpg",
        mimeType: String = "image/jpeg"
    ): String = withContext(Dispatchers.IO) {
        val fullUrl = "$baseUrl$endpoint"
        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                fieldName,
                fileName,
                fileData.toRequestBody(mimeType.toMediaType())
            )
            .build()

        val requestBuilder = Request.Builder()
            .url(fullUrl)
            .method(method.uppercase(), multipartBody)

        val token = sessionStorage.authToken
        if (!token.isNullOrEmpty()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = client.newCall(requestBuilder.build()).execute()
        response.use { res ->
            val responseBody = res.body?.string().orEmpty()
            if (res.code in 200..299) {
                return@withContext responseBody
            }
            val parsedError = extractErrorMessage(responseBody)
            throw ApiError.ServerError(parsedError ?: "Error del servidor: ${res.code}")
        }
    }

    private fun extractErrorMessage(raw: String): String? {
        return try {
            val obj = json.parseToJsonElement(raw).jsonObject
            obj["error"]?.jsonPrimitive?.content ?: obj["msg"]?.jsonPrimitive?.content
        } catch (_: Exception) {
            null
        }
    }
}

internal fun JsonObject.str(vararg keys: String): String? {
    for (k in keys) {
        val el = this[k] ?: continue
        if (el is JsonPrimitive && el.isString) {
            return el.content
        }
        if (el is JsonPrimitive) {
            return el.content
        }
    }
    return null
}

internal fun JsonObject.money(vararg keys: String): Double {
    for (k in keys) {
        val el = this[k] as? JsonPrimitive ?: continue
        el.doubleOrNull?.let { return it }
        el.intOrNull?.let { return it.toDouble() }
        el.content.toDoubleOrNull()?.let { return it }
    }
    return 0.0
}

internal fun JsonObject.intOrNull(vararg keys: String): Int? {
    for (k in keys) {
        val el = this[k] as? JsonPrimitive ?: continue
        el.intOrNull?.let { return it }
        el.content.toIntOrNull()?.let { return it }
    }
    return null
}

internal fun JsonObject.boolOrNull(vararg keys: String): Boolean? {
    for (k in keys) {
        val el = this[k] as? JsonPrimitive ?: continue
        el.booleanOrNull?.let { return it }
    }
    return null
}

internal fun JsonElement?.asObjOrNull(): JsonObject? = this as? JsonObject
