package com.flivo.core.model

import java.util.UUID

data class Payment(
    val id: String = UUID.randomUUID().toString(),
    val store: String,
    val concept: String = "Abono Víveres",
    val products: List<String> = emptyList(),
    val amount: String = "S/ 50.00",
    val amountValue: Double = 50.0,
    val time: String = "4:15 pm",
    val date: String = "",
    val method: String = "Efectivo",
    val reference: String? = null,
    val fiadoId: String? = null,
    val fiadoTotal: Double? = null,
    val fiadoEstado: String? = null
)

/**
 * Pagos agrupados por fecha (ej. "Hoy", "06 de sep 2026").
 */
data class PaymentGroup(
    val title: String,
    val month: String,
    val payments: List<Payment>
) {
    val id: String get() = "$month|$title"
}
