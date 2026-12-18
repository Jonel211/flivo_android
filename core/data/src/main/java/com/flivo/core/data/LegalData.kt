package com.flivo.core.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class LegalDataModel(
    val terms: TermsContent,
    val privacy: PrivacyContent
)

@Serializable
data class TermsContent(
    val intro: String,
    val description: String,
    val features: List<String>,
    val responsibility: String,
    val accuracy: String,
    val internalUse: String,
    val consent: String,
    val reports: String,
    val noInvoice: String,
    val property: String,
    val balance: String,
    val availability: String,
    val updates: String,
    val contact: String
)

@Serializable
data class PrivacyContent(
    val intro: String,
    val collectIntro: String,
    val collectedData: List<String>,
    val purposesIntro: String,
    val purposes: List<String>,
    val dataSecurity: String,
    val retention: String,
    val thirdPartiesIntro: String,
    val thirdParties: List<String>,
    val rights: String,
    val updates: String,
    val contactIntro: String,
    val contactChannels: List<String>
)

object LegalTextLoader {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile
    private var cached: LegalDataModel? = null

    fun load(context: Context): LegalDataModel {
        cached?.let { return it }
        val raw = context.assets.open("LegalData.json").bufferedReader().use { it.readText() }
        return json.decodeFromString<LegalDataModel>(raw).also { cached = it }
    }
}
