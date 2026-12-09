package com.ipeksavas.restfulapplication.domain.model

enum class PaymentType{
    CASH,
    CREDIT_CARD
}

enum class ReceiptStatus{
    WAITING,
    SUCCESSFUL,
    REFUNDED
}

data class Receipt(
    val id: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val paymentType: PaymentType,
    val status: ReceiptStatus = ReceiptStatus.WAITING,
    val timestamp: Long = System.currentTimeMillis()
)