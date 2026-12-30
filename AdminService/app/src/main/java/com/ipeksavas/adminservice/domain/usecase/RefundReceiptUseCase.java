package com.ipeksavas.adminservice.domain.usecase;

import com.ipeksavas.adminservice.domain.model.ReceiptStatus;
import com.ipeksavas.adminservice.domain.repository.ReceiptRepository;

public class RefundReceiptUseCase {
    private final ReceiptRepository repository;
    
    public RefundReceiptUseCase(ReceiptRepository repository) {
        this.repository = repository;
    }
    
    public boolean execute(int receiptId){
        if(receiptId <= 0){
            return false;
        }
        repository.updateReceiptStatus(receiptId, ReceiptStatus.REFUNDED);
        return true;
    }
}
