package com.ipeksavas.restfulapplication.presentation.receipts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.model.ReceiptStatus
import com.ipeksavas.restfulapplication.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class ReceiptsViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReceiptsUiState())
    val uiState = _uiState.asStateFlow()
    
    init {
        searchTransactions()
    }
    
    fun onSearchDateChange(newQuery: String) {
        _uiState.update {
            it.copy(searchDateQuery = newQuery)
        }
    }
    
    fun searchTransactions() {
        val rawQuery = _uiState.value.searchDateQuery
        val formattedDate = formatQueryDate(rawQuery)
        
        if (formattedDate == null) {
            _uiState.update {
                it.copy(userMessage = "Please enter a valid date in dd/MM/yyyy format")
            }
            return
        }
        
        _uiState.update {
            it.copy(isLoading = true, expandedReceiptId = null)
        }
        
        viewModelScope.launch {
            paymentRepository.getTransactionsByDate(formattedDate)
                .onSuccess { receipts ->
                    val successfulReceipts = receipts.filter {
                        it.status == ReceiptStatus.SUCCESSFUL
                    }
                    _uiState.update {
                        it.copy(
                            transactions = successfulReceipts,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userMessage = "Failed to load transactions: ${error.message ?: "Unknown error"}"
                        )
                    }
                }
        }
    }
    
    fun onReceiptClick(receiptId: String) {
        _uiState.update { currentState ->
            val nextExpandedId = if (currentState.expandedReceiptId == receiptId) {
                null
            } else {
                receiptId
            }
            currentState.copy(expandedReceiptId = nextExpandedId)
        }
    }
    
    fun onRefundClick(receipt: Receipt) {
        _uiState.update {
            it.copy(receiptToRefund = receipt)
        }
    }
    
    fun onDismissRefundDialog() {
        _uiState.update {
            it.copy(receiptToRefund = null)
        }
    }
    
    fun onConfirmRefund() {
        val targetReceipt = _uiState.value.receiptToRefund ?: return
        val receiptIdInt = targetReceipt.id.toIntOrNull()
        
        if (receiptIdInt == null) {
            _uiState.update {
                it.copy(
                    receiptToRefund = null,
                    userMessage = "Invalid receipt ID"
                )
            }
            return
        }
        
        _uiState.update { it.copy(receiptToRefund = null, isLoading = true) }
        
        viewModelScope.launch {
            paymentRepository.refundReceipt(receiptIdInt)
                .onSuccess {
                    _uiState.update {
                        it.copy(userMessage = "Return Successful - Please Process the Cash Refund")
                    }
                    searchTransactions()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userMessage = "Refund failed: ${error.message ?: "Unknown error"}"
                        )
                    }
                }
        }
    }
    
    fun onMessageShown(){
        _uiState.update{
            it.copy(userMessage = null)
        }
    }
    
    private fun formatQueryDate(inputDate: String): String? {
        val trimmed = inputDate.trim()
        if (trimmed.isEmpty()) return ""
        
        return try {
            val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
                isLenient = false
            }
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsedDate = inputFormat.parse(trimmed) ?: return null
            outputFormat.format(parsedDate)
        } catch (e: Exception) {
            null
        }
    }
    
    companion object{
        fun provideFactory(paymentRepository: PaymentRepository): ViewModelProvider.Factory{
            return object: ViewModelProvider.Factory{
                @Suppress("UNCHECKED_CAST")
                override fun<T: ViewModel> create(modelClass: Class<T>): T{
                    if(modelClass.isAssignableFrom(ReceiptsViewModel::class.java)){
                        return ReceiptsViewModel(paymentRepository) as T
                    }
                    throw IllegalArgumentException("Unknown Viewmodel class: ${modelClass.name}")
                }
            }
        }
    }
    
    
}