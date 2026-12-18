package com.flivo.core.network

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ProductoFiadoApi(
    val id: String?,
    val nombre: String,
    val precioVenta: Double?,
    val unidadMedida: String?,
    val tipoVenta: String?
)

data class FiadoDetalleApi(
    val producto: ProductoFiadoApi?,
    val cantidad: Double,
    val precioUnitario: Double,
    val subtotal: Double
)

data class FiadoApi(
    val id: String,
    val tienda: TiendaInfo?,
    val montoTotal: Double,
    val montoPagado: Double,
    val saldoPendiente: Double,
    val estado: String,
    val fechaCreacion: String,
    val fechaVencimiento: String?,
    val detalles: List<FiadoDetalleApi>
) {
    val dueDate: LocalDate?
        get() = try {
            fechaVencimiento?.take(10)?.let { LocalDate.parse(it) }
        } catch (_: Exception) {
            null
        }

    val daysUntilDue: Int?
        get() {
            if (saldoPendiente <= 0 || estado.lowercase() in listOf("pagado", "cancelado")) return null
            val due = dueDate ?: return null
            return ChronoUnit.DAYS.between(LocalDate.now(), due).toInt()
        }
}

class DebtsService(
    private val apiClient: ApiClient
) {
    suspend fun fetchMyDebts(): List<FiadoApi> {
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/mis-fiados",
            method = "GET"
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val fiadosArr = root["fiados"]?.jsonArray ?: emptyList()

            fiadosArr.mapNotNull { elem ->
                val obj = elem.asObjOrNull() ?: return@mapNotNull null
                val id = obj.str("id") ?: return@mapNotNull null
                val tiendaObj = obj["tienda"]?.asObjOrNull()
                val tienda = tiendaObj?.let { t ->
                    t.str("id")?.let { tId ->
                        TiendaInfo(
                            id = tId,
                            nombre = t.str("nombre") ?: "Tienda",
                            imagenUrl = t.str("imagenUrl", "imagen_url")?.trim()?.ifEmpty { null }
                        )
                    }
                }

                val detallesArr = obj["detalles"]?.jsonArray ?: emptyList()
                val detalles = detallesArr.mapNotNull { dElem ->
                    val dObj = dElem.asObjOrNull() ?: return@mapNotNull null
                    val prodObj = dObj["producto"]?.asObjOrNull()
                    val producto = prodObj?.let { p ->
                        ProductoFiadoApi(
                            id = p.str("id"),
                            nombre = p.str("nombre") ?: "Producto",
                            precioVenta = p.money("precioVenta", "precio_venta").takeIf { it > 0 },
                            unidadMedida = p.str("unidadMedida", "unidad_medida"),
                            tipoVenta = p.str("tipoVenta", "tipo_venta")
                        )
                    }
                    val cantidad = dObj.money("cantidad")
                    val rawUnit = dObj.money("precioUnitario", "precio_unitario")
                    val unitPrice = if (rawUnit > 0) rawUnit else (producto?.precioVenta ?: 0.0)
                    val rawSub = dObj.money("subtotal")
                    val subtotal = if (rawSub > 0) rawSub else (cantidad * unitPrice)

                    FiadoDetalleApi(
                        producto = producto,
                        cantidad = cantidad,
                        precioUnitario = unitPrice,
                        subtotal = subtotal
                    )
                }

                FiadoApi(
                    id = id,
                    tienda = tienda,
                    montoTotal = obj.money("montoTotal", "monto_total"),
                    montoPagado = obj.money("montoPagado", "monto_pagado"),
                    saldoPendiente = obj.money("saldoPendiente", "saldo_pendiente"),
                    estado = obj.str("estado") ?: "pendiente",
                    fechaCreacion = obj.str("fechaCreacion", "fecha_creacion") ?: "Sin fecha",
                    fechaVencimiento = obj.str("fechaVencimiento", "fecha_vencimiento"),
                    detalles = detalles
                )
            }
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }
}
