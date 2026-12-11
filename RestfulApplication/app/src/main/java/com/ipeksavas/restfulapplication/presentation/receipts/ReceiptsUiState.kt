package com.ipeksavas.restfulapplication.presentation.receipts

import com.ipeksavas.restfulapplication.domain.model.Receipt

data class ReceiptsUiState(
    val searchDateQuery: String = "",
    val transactions: List<Receipt> = emptyList(),
    val expandedReceiptId: String? = null,
    val receiptToRefund: Receipt? = null,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)
