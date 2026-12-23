package com.ipeksavas.restfulapplication.presentation.receipts

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ipeksavas.restfulapplication.data.source.ProductCatalog
import com.ipeksavas.restfulapplication.domain.model.CartItem
import com.ipeksavas.restfulapplication.domain.model.PaymentType
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.model.ReceiptStatus
import com.ipeksavas.restfulapplication.presentation.receipts.components.TransactionCard
import com.ipeksavas.restfulapplication.ui.theme.RestfulApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptsScreen(
    uiState: ReceiptsUiState,
    onNavigateBack: () -> Unit,
    onSearchDateChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onReceiptClick: (String) -> Unit,
    onRefundClick: (Receipt) -> Unit,
    onConfirmRefund: () -> Unit,
    onDismissRefundDialog: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
    ){
    
    val focusManager = LocalFocusManager.current
    
    if( uiState.receiptToRefund != null){
        AlertDialog(
            onDismissRequest = onDismissRefundDialog,
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text="Confirm Refund",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to refund this transaction?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmRefund,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ){
                    Text(
                        text ="Confirm",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissRefundDialog,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ){
                    Text(text = "Cancel")
                }
            }
        )
    }
    
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.userMessage){
        val message = uiState.userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = message,
            withDismissAction = true,
            duration = SnackbarDuration.Long
        )
        onMessageShown()
    }
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState){data->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Transactions", fontWeight = FontWeight.Bold)},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack){
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to the Cashier Screen"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ){ innerPadding->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start =16.dp, top =16.dp, end =16.dp)
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ){
                OutlinedTextField(
                    value = uiState.searchDateQuery,
                    onValueChange = onSearchDateChange,
                    label = {Text(text = "Date (dd/MM/yyyy)")},
                    leadingIcon ={
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearchClick()
                    }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onSearchClick()
                    },
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ){
                    Text(text = "Search", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            when{
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ){
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                uiState.transactions.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ){
                        Text(
                            text = "No transactions found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom =16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ){
                        items(
                            items = uiState.transactions,
                            key = { it.id }
                        ){ receipt->
                            TransactionCard(
                                receipt = receipt,
                                isExpanded = uiState.expandedReceiptId == receipt.id,
                                onCardClick = {onReceiptClick(receipt.id)},
                                onRefundClick = {onRefundClick(receipt)}
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ReceiptsScreenPreview() {
    val sampleProducts = ProductCatalog.products
    
    RestfulApplicationTheme {
        ReceiptsScreen(
            uiState = ReceiptsUiState(
                searchDateQuery = "04/02/2026",
                expandedReceiptId = "1",
                transactions = listOf(
                    Receipt(
                        id = "1",
                        items = listOf(
                            CartItem(product = sampleProducts[0], quantity = 2),
                            CartItem(product = sampleProducts[3], quantity = 1)
                        ),
                        totalAmount = 195.0,
                        paymentType = PaymentType.CASH,
                        status = ReceiptStatus.SUCCESSFUL
                    ),
                    Receipt(
                        id = "2",
                        items = listOf(
                            CartItem(product = sampleProducts[1], quantity = 1)
                        ),
                        totalAmount = 85.0,
                        paymentType = PaymentType.CREDIT_CARD,
                        status = ReceiptStatus.SUCCESSFUL
                    )
                )
            ),
            onNavigateBack = {},
            onSearchDateChange = {},
            onSearchClick = {},
            onReceiptClick = {},
            onRefundClick = {},
            onConfirmRefund = {},
            onDismissRefundDialog = {},
            onMessageShown = {}
        )
    }
}