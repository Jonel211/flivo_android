package com.flivo.core.network

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID

data class FiadoPaymentInfo(
    val id: String,
    val montoTotal: Double,
    val estado: String,
    val tienda: TiendaInfo?,
    val productos: List<String>?
)

data class PaymentApi(
    val id: String,
    val monto: Double,
    val fechaPago: String,
    val metodoPago: String,
    val referencia: String?,
    val notas: String?,
    val fiado: FiadoPaymentInfo?
)

class PaymentService(
    private val apiClient: ApiClient
) {
    suspend fun fetchMyPayments(): List<PaymentApi> {
        val raw = apiClient.requestRaw(
            endpoint = "/app-cliente/mis-pagos",
            method = "GET"
        )
        return try {
            val root = apiClient.json.parseToJsonElement(raw).jsonObject
            val pagosArr = root["pagos"]?.jsonArray ?: emptyList()

            pagosArr.mapNotNull { elem ->
                val obj = elem.asObjOrNull() ?: return@mapNotNull null
                val id = obj.str("id") ?: return@mapNotNull null
                val metodo = obj.str("metodo_pago", "metodoPago")
                    ?.takeIf { it.isNotEmpty() }
                    ?: obj.str("tipo_pago", "tipoPago")?.takeIf { it.isNotEmpty() }
                    ?: "efectivo"

                val fiadoObj = obj["fiado"]?.asObjOrNull()
                val fiado = fiadoObj?.let { f ->
                    val tiendaObj = f["tienda"]?.asObjOrNull()
                    val tienda = tiendaObj?.let { t ->
                        t.str("id")?.let { tId ->
                            TiendaInfo(
                                id = tId,
                                nombre = t.str("nombre") ?: "Tienda",
                                imagenUrl = t.str("imagenUrl", "imagen_url")?.trim()?.ifEmpty { null }
                            )
                        }
                    }
                    val productos = f["productos"]?.jsonArray?.mapNotNull { p ->
                        runCatching { p.jsonPrimitive.content }.getOrNull()
                    }
                    FiadoPaymentInfo(
                        id = f.str("id") ?: UUID.randomUUID().toString(),
                        montoTotal = f.money("monto_total", "montoTotal"),
                        estado = f.str("estado") ?: "pendiente",
                        tienda = tienda,
                        productos = productos
                    )
                }

                PaymentApi(
                    id = id,
                    monto = obj.money("monto"),
                    fechaPago = obj.str("fecha_pago", "fechaPago").orEmpty(),
                    metodoPago = metodo,
                    referencia = obj.str("referencia"),
                    notas = obj.str("notas"),
                    fiado = fiado
                )
            }
        } catch (e: ApiError) {
            throw e
        } catch (_: Exception) {
            throw ApiError.DecodingError
        }
    }
}
