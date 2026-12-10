package com.ipeksavas.restfulapplication.domain.repository

import com.ipeksavas.restfulapplication.domain.model.Receipt
import kotlinx.coroutines.flow.StateFlow

interface PaymentRepository {
    val isServiceConnected: StateFlow<Boolean>
    
    fun connectService()
    fun disconnectService()
    
    suspend fun sendPayment(receipt: Receipt): Result<Long>
    suspend fun getTransactionsByDate(date:String = ""): Result<List<Receipt>>
    suspend fun refundReceipt(receiptId: Int): Result<Unit>
}