package com.ipeksavas.restfulapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ipeksavas.restfulapplication.data.ipc.AdminServiceManager
import com.ipeksavas.restfulapplication.data.repository.PaymentRepositoryImpl
import com.ipeksavas.restfulapplication.presentation.cashier.CashierScreen
import com.ipeksavas.restfulapplication.presentation.cashier.CashierViewModel
import com.ipeksavas.restfulapplication.ui.theme.RestfulApplicationTheme

class MainActivity : ComponentActivity() {
    
    private val serviceManager by lazy{
        AdminServiceManager(applicationContext)
    }
    
    private val paymentRepository by lazy{
        PaymentRepositoryImpl(serviceManager)
    }
    
    private val cashierViewModel: CashierViewModel by viewModels{
        CashierViewModel.provideFactory(paymentRepository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent{
            RestfulApplicationTheme{
                val uiState by cashierViewModel.uiState.collectAsStateWithLifecycle()
                
                LaunchedEffect(uiState.userMessage){
                    uiState.userMessage?.let{message->
                        Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                        cashierViewModel.onMessageShown()
                    }
                }
                
                CashierScreen(
                    uiState = uiState,
                    onAddToCart = cashierViewModel::onAddToCart,
                    onCashPaymentClick = cashierViewModel::onCashPaymentClick,
                    onCardPaymentClick = cashierViewModel::onCardPaymentClick
                )
            }
        }
    }
}