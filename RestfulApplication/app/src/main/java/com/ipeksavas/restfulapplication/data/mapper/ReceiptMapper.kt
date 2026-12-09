package com.ipeksavas.restfulapplication.data.mapper

import com.ipeksavas.restfulapplication.data.dto.PaymentTransactionDto
import com.ipeksavas.restfulapplication.data.dto.ReceiptDto
import com.ipeksavas.restfulapplication.data.dto.ReceiptItemDto
import com.ipeksavas.restfulapplication.domain.model.CartItem
import com.ipeksavas.restfulapplication.domain.model.PaymentType
import com.ipeksavas.restfulapplication.domain.model.Product
import com.ipeksavas.restfulapplication.domain.model.Receipt
import com.ipeksavas.restfulapplication.domain.model.ReceiptStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Receipt.toTransactionDto(): PaymentTransactionDto {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    val formattedDate = formatter.format(Date(timestamp))
    
    return PaymentTransactionDto(
        receipt = ReceiptDto(
            receiptId = id.toIntOrNull() ?: 0,
            receiptDateTime = formattedDate,
            totalAmount = totalAmount,
            paymentType = paymentType.name,
            status = status.name
        ),
        items = items.map { cartItem ->
            ReceiptItemDto(
                productId = cartItem.product.id.toIntOrNull() ?: 0,
                productName = cartItem.product.name,
                productPrice = cartItem.product.price,
                productQuantity = cartItem.quantity,
                productDepartmentName = cartItem.product.departmentName
            )
        }
    )
}

fun PaymentTransactionDto.toDomainReceipt(): Receipt{
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    val parsedTimestamp = runCatching{
        formatter.parse(receipt.receiptDateTime)?.time
    }.getOrNull() ?: System.currentTimeMillis()
    
    val mappedPaymentType = runCatching{
        PaymentType.valueOf(receipt.paymentType)
    }.getOrDefault(PaymentType.CASH)
    
    val mappedStatus = runCatching{
        ReceiptStatus.valueOf(receipt.status)
    }.getOrDefault(ReceiptStatus.WAITING)
    
    val mappedItems = items.map{itemDto->
        CartItem(
            product = Product(
                id =itemDto.productId.toString(),
                name = itemDto.productName,
                departmentName = itemDto.productDepartmentName,
                price = itemDto.productPrice
            ),
            quantity = itemDto.productQuantity
        )
    }
    
    return Receipt(
        id = receipt.receiptId.toString(),
        items = mappedItems,
        totalAmount = receipt.totalAmount,
        paymentType = mappedPaymentType,
        status = mappedStatus,
        timestamp = parsedTimestamp
    )
}