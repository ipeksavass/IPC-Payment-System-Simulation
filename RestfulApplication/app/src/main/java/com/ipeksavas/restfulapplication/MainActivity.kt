package com.ipeksavas.restfulapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.ipeksavas.restfulapplication.data.ipc.AdminServiceManager
import com.ipeksavas.restfulapplication.data.repository.PaymentRepositoryImpl
import com.ipeksavas.restfulapplication.presentation.cashier.CashierViewModel
import com.ipeksavas.restfulapplication.presentation.navigation.AppNavGraph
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
                AppNavGraph(
                    cashierViewModel = cashierViewModel,
                    paymentRepository = paymentRepository
                )
            }
        }
    }
}