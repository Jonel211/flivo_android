package com.flivo.core.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.flivo.core.model.UserProfile
import com.flivo.core.network.ProfileService
import com.flivo.core.network.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File

data class ProfileUiState(
    val profile: UserProfile = UserProfile("", "", ""),
    val photoBitmap: Bitmap? = null,
    val isUploading: Boolean = false,
    val errorMessage: String? = null,
    val successBannerMessage: String? = null,
    val score: Int? = null,
    val category: String = "Sin historial"
)

class ProfileStore(
    private val context: Context,
    private val sessionStorage: SessionStorage,
    private val profileService: ProfileService
) {
    private val prefs = context.applicationContext.getSharedPreferences("flivo_profile", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        reload()
    }

    private val currentUserId: String
        get() = sessionStorage.userId ?: "guest"

    private val profileKey: String
        get() = "userProfile_$currentUserId"

    private fun photoFile(): File = File(context.filesDir, "profile-photo-$currentUserId.jpg")

    fun reload() {
        val rawSaved = prefs.getString(profileKey, null)
        val loadedProfile = if (rawSaved != null) {
            runCatching { json.decodeFromString<UserProfile>(rawSaved) }.getOrNull()
        } else {
            null
        } ?: UserProfile(
            firstName = sessionStorage.firstName.orEmpty(),
            lastName = sessionStorage.lastName.orEmpty(),
            phone = sessionStorage.phone.orEmpty()
        )

        val file = photoFile()
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null

        _state.value = ProfileUiState(
            profile = loadedProfile,
            photoBitmap = bitmap,
            score = null,
            category = "Sin historial"
        )
    }

    fun updateScoring(score: Int?, category: String) {
        _state.update { it.copy(score = score, category = category) }
    }

    fun update(
        firstName: String,
        lastName: String,
        phone: String? = null,
        address: String? = null
    ) {
        _state.update { current ->
            val updated = current.profile.copy(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phone = phone ?: current.profile.phone,
                address = if (address != null) address.trim().ifEmpty { null } else current.profile.address
            )
            prefs.edit().putString(profileKey, json.encodeToString(updated)).apply()
            current.copy(profile = updated)
        }
    }

    suspend fun refreshFromBackend() {
        val currentUser = currentUserId
        if (currentUser == "guest") return
        try {
            val updated = profileService.getProfile()
            if (currentUserId != currentUser || updated.id != currentUser) return
            update(
                firstName = updated.nombres,
                lastName = updated.apellidos,
                phone = updated.telefono,
                address = updated.direccion.orEmpty()
            )
        } catch (_: Exception) {
            // Conservamos el último perfil guardado si no hay conexión.
        }
    }

    fun setPhoto(bitmap: Bitmap?) {
        val file = photoFile()
        if (bitmap == null) {
            file.delete()
            _state.update { it.copy(photoBitmap = null) }
            return
        }
        val resized = resizeBitmap(bitmap, 600)
        runCatching {
            file.outputStream().use { out ->
                resized.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
        }
        _state.update { it.copy(photoBitmap = resized) }
    }

    suspend fun uploadPhotoToBackend(bitmap: Bitmap) {
        _state.update { it.copy(isUploading = true, errorMessage = null, successBannerMessage = null) }
        try {
            val resized = resizeBitmap(bitmap, 600)
            val bytes = ByteArrayOutputStream().use { baos ->
                resized.compress(Bitmap.CompressFormat.JPEG, 85, baos)
                baos.toByteArray()
            }
            profileService.uploadAvatar(bytes)
            setPhoto(resized)
            _state.update { it.copy(isUploading = false, successBannerMessage = "Foto de perfil actualizada") }
        } catch (e: Exception) {
            _state.update { it.copy(isUploading = false, errorMessage = e.message ?: "Error al subir la foto.") }
        }
    }

    fun clearBanners() {
        _state.update { it.copy(errorMessage = null, successBannerMessage = null) }
    }

    private fun resizeBitmap(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) return source
        val ratio = maxDimension.toFloat() / maxOf(width, height).toFloat()
        val newWidth = (width * ratio).toInt().coerceAtLeast(1)
        val newHeight = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newWidth, newHeight, true)
    }
}
