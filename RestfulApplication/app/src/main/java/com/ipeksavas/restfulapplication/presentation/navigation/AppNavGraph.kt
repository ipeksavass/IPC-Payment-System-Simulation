package com.ipeksavas.restfulapplication.presentation.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ipeksavas.restfulapplication.domain.repository.PaymentRepository
import com.ipeksavas.restfulapplication.presentation.cashier.CashierScreen
import com.ipeksavas.restfulapplication.presentation.cashier.CashierViewModel
import com.ipeksavas.restfulapplication.presentation.receipts.ReceiptsScreen
import com.ipeksavas.restfulapplication.presentation.receipts.ReceiptsViewModel

object Routes {
    const val CASHIER = "cashier"
    const val RECEIPTS = "receipts"
}

@Composable
fun AppNavGraph(
    cashierViewModel: CashierViewModel,
    paymentRepository: PaymentRepository,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    NavHost(
        navController = navController,
        startDestination = Routes.CASHIER,
        modifier = modifier
    ) {
        composable(route = Routes.CASHIER) {
            val uiState by cashierViewModel.uiState.collectAsStateWithLifecycle()
            
            LaunchedEffect(uiState.userMessage) {
                uiState.userMessage?.let { message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    cashierViewModel.onMessageShown()
                }
            }
            
            CashierScreen(
                uiState = uiState,
                onAddToCart = cashierViewModel::onAddToCart,
                onCashPaymentClick = cashierViewModel::onCashPaymentClick,
                onCardPaymentClick = cashierViewModel::onCardPaymentClick,
                onNavigateToReceipts = {
                    navController.navigate(Routes.RECEIPTS) {
                        launchSingleTop = true
                    }
                }
            )
        }
        
        composable(route = Routes.RECEIPTS) {
            val receiptsViewModel: ReceiptsViewModel = viewModel(
                factory = ReceiptsViewModel.provideFactory(paymentRepository)
            )
            
            val uiState by receiptsViewModel.uiState.collectAsStateWithLifecycle()
            
            LaunchedEffect(uiState.userMessage) {
                uiState.userMessage?.let { message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    receiptsViewModel.onMessageShown()
                }
            }
            
            ReceiptsScreen(
                uiState = uiState,
                onNavigateBack = {
                    navController.popBackStack(Routes.CASHIER, inclusive = false)
                },
                onSearchDateChange = receiptsViewModel::onSearchDateChange,
                onSearchClick = receiptsViewModel::searchTransactions,
                onReceiptClick = receiptsViewModel::onReceiptClick,
                onRefundClick = receiptsViewModel::onRefundClick,
                onConfirmRefund = receiptsViewModel::onConfirmRefund,
                onDismissRefundDialog = receiptsViewModel::onDismissRefundDialog,
            )
        }
        
    }
}