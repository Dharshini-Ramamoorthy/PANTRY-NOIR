package com.pantrynoir.cooking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ConfirmCookingRequest(
        @NotBlank(message = "Idempotency key is required")
        String idempotencyKey,

        @NotBlank(message = "Meal name is required")
        String mealName,

        String thumbnail,
        String cuisine,
        String category,

        @NotEmpty(message = "Select at least one pantry ingredient to deduct")
        @Valid
        List<IngredientDeduction> deductions
) {
    public record IngredientDeduction(
            @NotNull(message = "Pantry item ID is required")
            Long pantryItemId,

            @NotNull(message = "Quantity to deduct is required")
            @DecimalMin(value = "0.001", message = "Quantity to deduct must be greater than zero")
            BigDecimal quantityToDeduct
    ) {
    }
}
