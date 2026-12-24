package com.pantrynoir.pantry.service;

import com.pantrynoir.pantry.dto.DeductIngredientsRequest;
import com.pantrynoir.pantry.dto.DeductionResultResponse;
import com.pantrynoir.pantry.entity.ExpiryPreset;
import com.pantrynoir.pantry.entity.PantryItem;
import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.entity.UrgencyLevel;
import com.pantrynoir.pantry.exception.ResourceNotFoundException;
import com.pantrynoir.pantry.repository.PantryItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PantryServiceTest {

    @Mock
    private PantryItemRepository repository;

    private PantryService service;

    @BeforeEach
    void setUp() {
        service = new PantryService(repository);
    }

    @Test
    void resolvesExpiryPresetsAccurately() {
        LocalDate today = LocalDate.now();
        assertEquals(today, service.resolveExpiryDate(ExpiryPreset.TODAY, null));
        assertEquals(today.plusDays(2), service.resolveExpiryDate(ExpiryPreset.TWO_DAYS, null));
        assertEquals(today.plusDays(5), service.resolveExpiryDate(ExpiryPreset.FIVE_DAYS, null));
        assertEquals(today.plusDays(7), service.resolveExpiryDate(ExpiryPreset.ONE_WEEK, null));
        assertEquals(today.plusDays(14), service.resolveExpiryDate(ExpiryPreset.TODAY, today.plusDays(14)));
    }

    @Test
    void classifiesUrgencyLevelsCorrectly() {
        LocalDate today = LocalDate.now();
        assertEquals(UrgencyLevel.CRITICAL, service.classifyUrgency(today, PantryStatus.ACTIVE, today));
        assertEquals(UrgencyLevel.CRITICAL, service.classifyUrgency(today.plusDays(1), PantryStatus.ACTIVE, today));
        assertEquals(UrgencyLevel.WARNING, service.classifyUrgency(today.plusDays(2), PantryStatus.ACTIVE, today));
        assertEquals(UrgencyLevel.WARNING, service.classifyUrgency(today.plusDays(3), PantryStatus.ACTIVE, today));
        assertEquals(UrgencyLevel.FRESH, service.classifyUrgency(today.plusDays(4), PantryStatus.ACTIVE, today));
        assertEquals(UrgencyLevel.EXPIRED, service.classifyUrgency(today.minusDays(1), PantryStatus.ACTIVE, today));
    }

    @Test
    void partialDeductionKeepsItemActive() {
        PantryItem chicken = new PantryItem();
        chicken.setId(10L);
        chicken.setUserId(1L);
        chicken.setIngredientName("chicken");
        chicken.setDisplayName("Chicken");
        chicken.setQuantity(new BigDecimal("500"));
        chicken.setUnit("g");
        chicken.setExpiryDate(LocalDate.now().plusDays(2));
        chicken.setStatus(PantryStatus.ACTIVE);

        when(repository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(chicken));
        when(repository.save(any(PantryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        DeductionResultResponse result = service.deductIngredients(1L,
                new DeductIngredientsRequest(List.of(
                        new DeductIngredientsRequest.DeductItem(10L, new BigDecimal("200")))));

        assertEquals(new BigDecimal("300"), result.items().get(0).remainingQuantity());
        assertEquals(PantryStatus.ACTIVE, result.items().get(0).newStatus());
    }

    @Test
    void fullDeductionMarksItemUsed() {
        PantryItem spinach = new PantryItem();
        spinach.setId(11L);
        spinach.setUserId(1L);
        spinach.setIngredientName("spinach");
        spinach.setDisplayName("Spinach");
        spinach.setQuantity(new BigDecimal("200"));
        spinach.setUnit("g");
        spinach.setExpiryDate(LocalDate.now().plusDays(1));
        spinach.setStatus(PantryStatus.ACTIVE);

        when(repository.findByIdAndUserId(11L, 1L)).thenReturn(Optional.of(spinach));
        when(repository.save(any(PantryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        DeductionResultResponse result = service.deductIngredients(1L,
                new DeductIngredientsRequest(List.of(
                        new DeductIngredientsRequest.DeductItem(11L, new BigDecimal("200")))));

        assertEquals(0, result.items().get(0).remainingQuantity().compareTo(BigDecimal.ZERO));
        assertEquals(PantryStatus.USED, result.items().get(0).newStatus());
    }

    @Test
    void deductionRejectsItemNotOwnedByUser() {
        when(repository.findByIdAndUserId(99L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deductIngredients(2L,
                new DeductIngredientsRequest(List.of(
                        new DeductIngredientsRequest.DeductItem(99L, new BigDecimal("10"))))));
    }
}
