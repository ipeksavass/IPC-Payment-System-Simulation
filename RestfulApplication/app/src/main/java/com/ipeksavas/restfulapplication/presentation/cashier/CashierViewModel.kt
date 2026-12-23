package com.ipeksavas.restfulapplication.presentation.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ipeksavas.restfulapplication.data.source.ProductCatalog
import com.ipeksavas.restfulapplication.domain.model.CartItem
import com.ipeksavas.restfulapplication.domain.model.PaymentType
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CashierViewModel(
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    private val  _uiState = MutableStateFlow(CashierUiState(products = ProductCatalog.products))
    val uiState = _uiState.asStateFlow()
    
    init{
        paymentRepository.connectService()
        viewModelScope.launch{
            paymentRepository.isServiceConnected.collect{ connected->
                _uiState.update{
                    it.copy(isServiceConnected = connected)
                }
            }
        }
    }
    fun onAddToCart(productId:String){
        _uiState.update{ currentState->
            val product = currentState.products.find { it.id == productId }
                ?: return@update currentState
            
            val isAlreadyInCart = currentState.cartItems.any { it.product.id == productId }
            
            val updatedCart = if (isAlreadyInCart){
                currentState.cartItems.map { item->
                    if( item.product.id == productId){
                        item.copy( quantity = item.quantity + 1)
                    }else{
                        item
                    }
                }
            }else{
                currentState.cartItems + CartItem(product, 1)
            }
            currentState.copy( cartItems = updatedCart)
        }
    }
    
    fun onCashPaymentClick(){
        processPayment(paymentMethod = PaymentType.CASH)
    }
    
    fun onCardPaymentClick(){
        processPayment(paymentMethod = PaymentType.CREDIT_CARD)
    }
    
    fun onMessageShown(){
        _uiState.update{ it.copy(userMessage = null) }
    }
    
    private fun processPayment(paymentMethod: PaymentType){
        val currentState = _uiState.value
        if(currentState.cartItems.isEmpty() || currentState.isLoading) return
        
        val receipt = Receipt(
            id = "0",
            items = currentState.cartItems,
            totalAmount = currentState.totalAmount,
            paymentType = paymentMethod
        )
        
        _uiState.update{it.copy(isLoading = true)}
        
        viewModelScope.launch{
            paymentRepository.sendPayment(receipt)
                .onSuccess{savedReceiptId->
                    _uiState.update{state->
                        state.copy(
                            cartItems = emptyList(),
                            isLoading = false,
                            userMessage = "${receipt.paymentType} payment is completed successfully (Receipt #$savedReceiptId): ₺${receipt.totalAmount}"
                        )
                    }
                }
                .onFailure{error->
                    _uiState.update{state->
                        state.copy(
                            isLoading = false,
                            userMessage = "Payment failed: ${error.message ?: "Unknown error"}"
                        )
                    }
                }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        paymentRepository.disconnectService()
    }
    
    companion object{
        fun provideFactory(paymentRepository: PaymentRepository) : ViewModelProvider.Factory{
            return object: ViewModelProvider.Factory{
                @Suppress("UNCHECKED_CAST")
                override fun <T: ViewModel> create (modelClass: Class<T>): T{
                    if(modelClass.isAssignableFrom(CashierViewModel::class.java)){
                        return CashierViewModel(paymentRepository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}