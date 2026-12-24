package com.pantrynoir.pantry.dto;

import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.entity.UrgencyLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PantryItemResponse(
        Long id,
        Long userId,
        String ingredientName,
        String displayName,
        BigDecimal quantity,
        String unit,
        LocalDate addedDate,
        LocalDate expiryDate,
        long daysRemaining,
        UrgencyLevel urgencyLevel,
        PantryStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
