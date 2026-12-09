package com.ipeksavas.restfulapplication.data.dto

data class PaymentTransactionDto(
    val receipt : ReceiptDto,
    val items: List<ReceiptItemDto> = emptyList()
)
