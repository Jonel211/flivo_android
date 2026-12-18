package com.flivo.core.model

import java.util.UUID

data class CreditItem(
    val id: String = UUID.randomUUID().toString(),
    val quantityText: String,
    val name: String,
    val unitPrice: Double,
    val subtotal: Double
)

data class Credit(
    val id: String = UUID.randomUUID().toString(),
    val storeName: String = "",
    val amount: String,
    val totalAmountValue: Double = 0.0,
    val paidAmountValue: Double = 0.0,
    val remainingAmountValue: Double = 0.0,
    val items: String,
    val itemDetails: List<CreditItem> = emptyList(),
    val createdAt: String? = null,
    val rawCreatedDate: String = "",
    val date: String,
    val status: Status,
    val footnote: String
) {
    enum class Status {
        OVERDUE,
        PENDING,
        PARTIAL,
        PAID,
        CANCELLED
    }
}
