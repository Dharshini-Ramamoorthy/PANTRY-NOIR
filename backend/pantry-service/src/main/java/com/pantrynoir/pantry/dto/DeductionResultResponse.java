package com.pantrynoir.pantry.dto;

import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.entity.UrgencyLevel;

import java.math.BigDecimal;
import java.util.List;

public record DeductionResultResponse(
        List<DeductedItemSnapshot> items
) {
    public record DeductedItemSnapshot(
            Long pantryItemId,
            String ingredientName,
            String displayName,
            String unit,
            BigDecimal previousQuantity,
            BigDecimal deductedQuantity,
            BigDecimal remainingQuantity,
            PantryStatus previousStatus,
            PantryStatus newStatus,
            UrgencyLevel urgencyLevel
    ) {
    }
}
