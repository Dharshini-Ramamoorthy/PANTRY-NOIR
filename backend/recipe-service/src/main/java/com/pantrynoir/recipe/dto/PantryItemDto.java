package com.pantrynoir.recipe.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PantryItemDto(
        Long id,
        Long userId,
        String ingredientName,
        String displayName,
        BigDecimal quantity,
        String unit,
        LocalDate expiryDate,
        long daysRemaining,
        String urgencyLevel,
        String status
) {
}
