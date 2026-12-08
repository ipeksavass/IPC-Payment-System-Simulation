package com.ipeksavas.restfulapplication.presentation.cashier

import androidx.lifecycle.ViewModel
import com.ipeksavas.restfulapplication.data.source.ProductCatalog
import com.ipeksavas.restfulapplication.domain.model.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CashierViewModel : ViewModel() {
    private val  _uiState = MutableStateFlow(CashierUiState(products = ProductCatalog.products))
    val uiState = _uiState.asStateFlow()
    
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
        processPayment("CASH")
    }
    
    fun onCardPaymentClick(){
        processPayment("CREDIT_CARD")
    }
    
    fun onMessageShown(){
        _uiState.update{ it.copy(userMessage = null) }
    }
    
    private fun processPayment(paymentMethod: String){
        _uiState.update{ currentState->
            if(currentState.cartItems.isEmpty()){
                return@update currentState
            }
            
            val paidAmount = currentState.totalAmount
            
            currentState.copy(
                cartItems = emptyList(),
                userMessage = "$paymentMethod payment completed: $paidAmount₺")
        }
    }
}