package com.ipeksavas.restfulapplication.data.repository

import android.os.Bundle
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ipeksavas.restfulapplication.data.dto.PaymentTransactionDto
import com.ipeksavas.restfulapplication.data.ipc.AdminServiceManager
import com.ipeksavas.restfulapplication.data.mapper.toDomainReceipt
import com.ipeksavas.restfulapplication.data.mapper.toTransactionDto
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.repository.PaymentRepository
import com.ipeksavas.restfulapplication.utils.IpcProtocol
import kotlinx.coroutines.flow.StateFlow

class PaymentRepositoryImpl(
    private val serviceManager: AdminServiceManager,
    private val gson: Gson = Gson()
    ): PaymentRepository {
    
    override val isServiceConnected: StateFlow<Boolean> = serviceManager.isConnected
    
    override fun connectService() {
        serviceManager.bind()
    }
    
    override fun disconnectService() {
        serviceManager.unbind()
    }
    
    override suspend fun sendPayment(receipt: Receipt): Result<Long> {
        val jsonPayload = gson.toJson(receipt.toTransactionDto())
        val payload = Bundle().apply{
            putString(IpcProtocol.KEY_PAYMENT_DATA,jsonPayload)
        }
        return serviceManager.sendRequest(IpcProtocol.MSG_SEND_PAYMENT, payload)
            .mapCatching{responseBundle->
                val savedReceiptId = responseBundle.getLong(IpcProtocol.KEY_PAYMENT_RESPONSE, -1L)
                if(savedReceiptId == -1L){
                    throw IllegalStateException("AdminService failed to save the receipt. Invalid receipt ID returned.")
                }
                savedReceiptId
            }
    }
    
    override suspend fun getTransactionsByDate(date: String): Result<List<Receipt>> {
        val payload = Bundle().apply {
            putString(IpcProtocol.KEY_QUERY_DATE, date)
        }
        
        return serviceManager.sendRequest(IpcProtocol.MSG_GET_TRANSACTIONS, payload)
            .mapCatching { responseBundle ->
                val jsonResponse = responseBundle.getString(IpcProtocol.KEY_RESPONSE_DATA)
                if (jsonResponse.isNullOrBlank()){
                    emptyList()
                } else {
                    val listType = object : TypeToken<List<PaymentTransactionDto>>() {}.type
                    val dtoList: List<PaymentTransactionDto> =
                        gson.fromJson(jsonResponse, listType) ?: emptyList()
                    dtoList.map{ it.toDomainReceipt()}
                }
            }
    }
    
    override suspend fun refundReceipt(receiptId: Int): Result<Unit> {
        val payload = Bundle().apply{
            putInt(IpcProtocol.KEY_RECEIPT_ID, receiptId)
        }
        
        return serviceManager.sendRequest(IpcProtocol.MSG_REFUND_REQUEST, payload)
            .mapCatching{ responseBundle ->
                val resultId = responseBundle.getLong(IpcProtocol.KEY_PAYMENT_RESPONSE, -1L)
                if(resultId == -1L){
                    throw IllegalStateException("AdminService failed to refund the receipt.")
                }
            }
    }
    
}