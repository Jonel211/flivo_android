package com.flivo.core.network

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

data class TiendaInfo(
    val id: String,
    val nombre: String,
    val imagenUrl: String? = null
)

data class StoreSummary(
    val tienda: TiendaInfo,
    val limiteCredito: Double,
    val saldoActual: Double,
    val scorePagador: Int?,
    val categoriaPagador: String
) {
    val id: String get() = tienda.id
}

data class ClientSummaryResult(
    val score: Int?,
    val category: String,
    val totalOwed: Double,
    val stores: List<StoreSummary>
)

class SummaryService(
    private val apiClient: ApiClient
) {
    suspend fun fetchMySummary(): ClientSummaryResult {
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/mi-resumen",
            method = "GET"
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val resumenGlobal = root["resumenGlobal"]?.asObjOrNull()
                ?: root["resumen_global"]?.asObjOrNull()
            val totalOwed = resumenGlobal?.money("saldoTotalPendiente", "saldo_total_pendiente") ?: 0.0

            val detalleArr = root["detallePorTienda"]?.jsonArray
                ?: root["detalle_por_tienda"]?.jsonArray
                ?: emptyList()

            val stores = detalleArr.mapNotNull { elem ->
                val obj = elem.asObjOrNull() ?: return@mapNotNull null
                val tiendaObj = obj["tienda"]?.asObjOrNull() ?: return@mapNotNull null
                val tiendaId = tiendaObj.str("id") ?: return@mapNotNull null
                val tiendaNombre = tiendaObj.str("nombre") ?: "Tienda"
                val imagenUrl = tiendaObj.str("imagenUrl", "imagen_url")?.trim()?.ifEmpty { null }

                StoreSummary(
                    tienda = TiendaInfo(id = tiendaId, nombre = tiendaNombre, imagenUrl = imagenUrl),
                    limiteCredito = obj.money("limiteCredito", "limite_credito"),
                    saldoActual = obj.money("saldoActual", "saldo_actual"),
                    scorePagador = obj.intOrNull("scorePagador", "score_pagador"),
                    categoriaPagador = obj.str("categoriaPagador", "categoria_pagador") ?: "Sin historial"
                )
            }

            val scores = stores.mapNotNull { it.scorePagador }
            val score = if (scores.isEmpty()) null else scores.sum() / scores.size
            val category = when {
                score == null -> "Sin historial"
                score >= 90 -> "Excelente pagador"
                score >= 75 -> "Buen pagador"
                score >= 50 -> "Pagador regular"
                else -> "En mora"
            }

            ClientSummaryResult(
                score = score,
                category = category,
                totalOwed = totalOwed,
                stores = stores
            )
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }
}
