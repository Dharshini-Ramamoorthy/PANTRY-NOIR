package com.pantrynoir.cooking.service;

import com.pantrynoir.cooking.client.ImpactClient;
import com.pantrynoir.cooking.client.PantryClient;
import com.pantrynoir.cooking.dto.ConfirmCookingRequest;
import com.pantrynoir.cooking.dto.CookingHistoryResponse;
import com.pantrynoir.cooking.entity.CookingHistory;
import com.pantrynoir.cooking.entity.CookingOperation;
import com.pantrynoir.cooking.entity.OperationStatus;
import com.pantrynoir.cooking.repository.CookingHistoryRepository;
import com.pantrynoir.cooking.repository.CookingOperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CookingServiceTest {

    @Mock
    private CookingOperationRepository operationRepository;
    @Mock
    private CookingHistoryRepository historyRepository;
    @Mock
    private PantryClient pantryClient;
    @Mock
    private ImpactClient impactClient;

    private CookingService service;

    @BeforeEach
    void setUp() {
        service = new CookingService(operationRepository, historyRepository, pantryClient, impactClient);
    }

    @Test
    void duplicateIdempotencyKeyReturnsExistingCompletedResultWithoutRededucting() {
        CookingOperation completed = new CookingOperation();
        completed.setId(55L);
        completed.setStatus(OperationStatus.COMPLETED);

        CookingHistory existingHistory = new CookingHistory();
        existingHistory.setId(77L);
        existingHistory.setMealId("52772");
        existingHistory.setMealName("Teriyaki Chicken");
        existingHistory.setCookedAt(LocalDateTime.now());
        existingHistory.setItemsRescued(2);

        when(operationRepository.findByIdempotencyKey("idem-123")).thenReturn(Optional.of(completed));
        when(historyRepository.findByOperationId(55L)).thenReturn(Optional.of(existingHistory));

        ConfirmCookingRequest req = new ConfirmCookingRequest(
                "idem-123", "Teriyaki Chicken", null, "Japanese", "Chicken",
                List.of(new ConfirmCookingRequest.IngredientDeduction(1L, new BigDecimal("200")))
        );

        CookingHistoryResponse response = service.confirmCooking(1L, "52772", req);
        assertEquals(77L, response.id());
        verifyNoInteractions(pantryClient, impactClient);
    }

    @Test
    void compensatesPantryDeductionWhenImpactServiceFails() {
        when(operationRepository.findByIdempotencyKey("idem-fail")).thenReturn(Optional.empty());
        when(operationRepository.save(any(CookingOperation.class))).thenAnswer(inv -> {
            CookingOperation op = inv.getArgument(0);
            if (op.getId() == null) op.setId(1L);
            return op;
        });

        PantryClient.DeductionSnapshot snapshot = new PantryClient.DeductionSnapshot(List.of(
                new PantryClient.DeductionSnapshot.Entry(
                        10L, "chicken", "Chicken", "g",
                        new BigDecimal("500"), new BigDecimal("200"), new BigDecimal("300"),
                        "ACTIVE", "ACTIVE", "WARNING"
                )
        ));
        when(pantryClient.deduct(eq(1L), any())).thenReturn(snapshot);
        when(historyRepository.save(any(CookingHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("impact-service unavailable")).when(impactClient).recordCooking(eq(1L), any());

        ConfirmCookingRequest req = new ConfirmCookingRequest(
                "idem-fail", "Teriyaki Chicken", null, "Japanese", "Chicken",
                List.of(new ConfirmCookingRequest.IngredientDeduction(10L, new BigDecimal("200")))
        );

        assertThrows(IllegalStateException.class, () -> service.confirmCooking(1L, "52772", req));
        verify(pantryClient).restore(1L, snapshot);
    }
}
