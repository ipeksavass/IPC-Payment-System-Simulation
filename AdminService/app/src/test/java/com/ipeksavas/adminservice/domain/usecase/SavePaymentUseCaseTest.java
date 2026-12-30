package com.ipeksavas.adminservice.domain.usecase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ipeksavas.adminservice.data.entity.Receipt;
import com.ipeksavas.adminservice.data.entity.ReceiptItem;
import com.ipeksavas.adminservice.data.entity.ReceiptWithItems;
import com.ipeksavas.adminservice.domain.model.ReceiptStatus;
import com.ipeksavas.adminservice.domain.repository.ReceiptRepository;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SavePaymentUseCaseTest {

    private static class FakeReceiptRepository implements ReceiptRepository {
        long nextIdToReturn = 1;
        boolean saveCalled = false;
        List<Integer> deletedIds = new ArrayList<>();
        
        @Override
        public long saveReceipt(Receipt receipt, List<ReceiptItem> items) {
            saveCalled = true;
            return nextIdToReturn;
        }
        
        @Override
        public void deleteReceiptById(int id) {
            deletedIds.add(id);
        }
        
        @Override
        public List<ReceiptWithItems> getTransactionsByDate(String date) {
            return Collections.emptyList();
        }
        
        @Override
        public void updateReceiptStatus(int receiptId, ReceiptStatus newStatus) {
        
        }
    }
    
    @Test
    public void whenReceiptIdIsMultipleOf10_deletesReceiptAndReturnsMinusOne(){
        FakeReceiptRepository fakeRepo = new FakeReceiptRepository();
        fakeRepo.nextIdToReturn =10;
        SavePaymentUseCase useCase = new SavePaymentUseCase(fakeRepo);
        Receipt receipt = new Receipt();
        
        long result = useCase.execute(receipt, Collections.emptyList());
        
        assertEquals(-1L, result);
        assertEquals(1, fakeRepo.deletedIds.size());
        assertEquals(Integer.valueOf(10), fakeRepo.deletedIds.get(0));
        assertEquals("WAITING", receipt.getStatus());
    }
    
    @Test
    public void whenReceiptIdIsNotMultipleOf10_returnsIdWithoutDeleting() {
        // 1. Arrange (Hazırla)
        FakeReceiptRepository fakeRepo = new FakeReceiptRepository();
        fakeRepo.nextIdToReturn = 9;
        SavePaymentUseCase useCase = new SavePaymentUseCase(fakeRepo);
        Receipt receipt = new Receipt();

        // 2. Act (Çalıştır)
        long result = useCase.execute(receipt, Collections.emptyList());

        // 3. Assert (Doğrula)
        assertEquals(9L, result);
        assertTrue(fakeRepo.deletedIds.isEmpty());
    }

    @Test
    public void whenReceiptIsNull_returnsMinusOneWithoutSaving() {
        // 1. Arrange (Hazırla)
        FakeReceiptRepository fakeRepo = new FakeReceiptRepository();
        SavePaymentUseCase useCase = new SavePaymentUseCase(fakeRepo);

        // 2. Act (Çalıştır)
        long result = useCase.execute(null, Collections.emptyList());

        // 3. Assert (Doğrula)
        assertEquals(-1L, result);
        assertFalse(fakeRepo.saveCalled);
        assertTrue(fakeRepo.deletedIds.isEmpty());
    }
}
