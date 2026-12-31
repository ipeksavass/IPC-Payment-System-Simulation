package com.ipeksavas.paymentapplication.utils

object PaymentIpcProtocol {
    const val ADMIN_SERVICE_PACKAGE = "com.ipeksavas.adminservice"
    const val ADMIN_SERVICE_CLASS = "com.ipeksavas.adminservice.service.AdminService"
    
    const val MSG_UPDATE_PAYMENT_STATUS = 5
    
    const val KEY_RECEIPT_ID = "receiptId"
    const val KEY_IS_SUCCESS = "isSuccess"
    const val KEY_TOTAL_AMOUNT = "totalAmount"
}