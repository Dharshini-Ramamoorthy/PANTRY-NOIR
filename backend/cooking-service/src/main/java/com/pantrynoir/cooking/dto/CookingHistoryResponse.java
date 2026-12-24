package com.pantrynoir.cooking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CookingHistoryResponse(
        Long id,
        String mealId,
        String mealName,
        String thumbnail,
        String cuisine,
        String category,
        LocalDateTime cookedAt,
        int itemsRescued,
        String operationStatus,
        List<RescuedIngredientDto> rescuedIngredients
) {
    public record RescuedIngredientDto(
            Long pantryItemId,
            String ingredientName,
            String displayName,
            String unit,
            BigDecimal deductedQuantity,
            BigDecimal remainingQuantity,
            boolean markedUsed,
            String urgencyLevel
    ) {
    }
}
