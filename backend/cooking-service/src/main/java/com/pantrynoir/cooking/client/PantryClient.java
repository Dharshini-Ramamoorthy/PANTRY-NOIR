package com.pantrynoir.cooking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "pantry-service")
public interface PantryClient {

    @PostMapping("/api/pantry/internal/deduct")
    DeductionSnapshot deduct(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody DeductPayload request
    );

    @PostMapping("/api/pantry/internal/restore")
    void restore(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody DeductionSnapshot snapshot
    );

    record DeductPayload(List<Item> items) {
        public record Item(Long pantryItemId, BigDecimal quantityToDeduct) {
        }
    }

    record DeductionSnapshot(List<Entry> items) {
        public record Entry(
                Long pantryItemId,
                String ingredientName,
                String displayName,
                String unit,
                BigDecimal previousQuantity,
                BigDecimal deductedQuantity,
                BigDecimal remainingQuantity,
                String previousStatus,
                String newStatus,
                String urgencyLevel
        ) {
        }
    }
}
