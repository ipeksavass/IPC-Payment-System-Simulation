package com.ipeksavas.restfulapplication.presentation.receipts.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ipeksavas.restfulapplication.data.source.ProductCatalog
import com.ipeksavas.restfulapplication.domain.model.CartItem
import com.ipeksavas.restfulapplication.domain.model.PaymentType
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.model.ReceiptStatus
import com.ipeksavas.restfulapplication.ui.theme.RestfulApplicationTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionCard(
    receipt: Receipt,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onRefundClick: () -> Unit,
    modifier: Modifier = Modifier
){
    val formattedDate = remember(receipt.timestamp){
        SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(receipt.timestamp))
    }
    
    Card(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ){
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ){
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Column{
                    Text(
                        text = "Transaction #${receipt.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$formattedDate ~ ${receipt.paymentType.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text(
                        text = "₺${receipt.totalAmount}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if(isExpanded){
                            Icons.Default.KeyboardArrowUp
                        }else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if(isExpanded){
                            "Collapse Transaction Details"
                        }else{
                            "Expand Transaction Details"
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            AnimatedVisibility(visible = isExpanded){
                Column( modifier = Modifier.fillMaxWidth()){
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    
                    Text(
                        text = "Sold Products:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    receipt.items.forEach{ item->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ){
                            Text(
                                text= "${item.product.name} x ${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text= "₺${item.totalPrice}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onRefundClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ){Text(text="Refund Transaction", fontWeight = FontWeight.Bold)}
                }
                
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionCardPreview() {
    val sampleProducts = ProductCatalog.products
    RestfulApplicationTheme {
        TransactionCard(
            receipt = Receipt(
                id = "1",
                items = listOf(
                    CartItem(product = sampleProducts[0], quantity = 2),
                    CartItem(product = sampleProducts[3], quantity = 1)
                ),
                totalAmount = 195.0,
                paymentType = PaymentType.CASH,
                status = ReceiptStatus.SUCCESSFUL
            ),
            isExpanded = true,
            onCardClick = {},
            onRefundClick = {}
        )
    }
}