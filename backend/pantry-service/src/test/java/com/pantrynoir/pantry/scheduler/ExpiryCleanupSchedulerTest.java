package com.pantrynoir.pantry.scheduler;

import com.pantrynoir.pantry.entity.PantryItem;
import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.repository.PantryItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpiryCleanupSchedulerTest {

    @Mock
    private PantryItemRepository repository;

    @Test
    void marksOverdueItemsExpiredWithoutDeleting() {
        PantryItem overdue = new PantryItem();
        overdue.setId(1L);
        overdue.setStatus(PantryStatus.ACTIVE);
        overdue.setExpiryDate(LocalDate.now().minusDays(1));

        when(repository.findByStatusAndExpiryDateBefore(PantryStatus.ACTIVE, LocalDate.now()))
                .thenReturn(List.of(overdue));

        ExpiryCleanupScheduler scheduler = new ExpiryCleanupScheduler(repository);
        int count = scheduler.markExpiredItems();

        assertEquals(1, count);
        assertEquals(PantryStatus.EXPIRED, overdue.getStatus());
        verify(repository).saveAll(List.of(overdue));
    }
}
