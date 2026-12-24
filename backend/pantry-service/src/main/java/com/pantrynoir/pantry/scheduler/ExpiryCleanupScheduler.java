package com.pantrynoir.pantry.scheduler;

import com.pantrynoir.pantry.entity.PantryItem;
import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.repository.PantryItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class ExpiryCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiryCleanupScheduler.class);
    private final PantryItemRepository repository;

    public ExpiryCleanupScheduler(PantryItemRepository repository) {
        this.repository = repository;
    }

    @Scheduled(cron = "${pantry.expiry.cleanup-cron:0 5 0 * * *}")
    @Transactional
    public int markExpiredItems() {
        LocalDate today = LocalDate.now();
        // Only items strictly BEFORE today become EXPIRED. Items expiring today remain ACTIVE (CRITICAL).
        List<PantryItem> overdue = repository.findByStatusAndExpiryDateBefore(PantryStatus.ACTIVE, today);
        for (PantryItem item : overdue) {
            item.setStatus(PantryStatus.EXPIRED);
        }
        if (!overdue.isEmpty()) {
            repository.saveAll(overdue);
            log.info("Marked {} pantry item(s) as EXPIRED (expiry before {})", overdue.size(), today);
        }
        return overdue.size();
    }
}
