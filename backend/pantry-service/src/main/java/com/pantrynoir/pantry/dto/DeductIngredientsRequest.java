package com.pantrynoir.pantry.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record DeductIngredientsRequest(
        @NotEmpty(message = "At least one ingredient deduction is required")
        @Valid
        List<DeductItem> items
) {
    public record DeductItem(
            @NotNull(message = "Pantry item ID is required")
            Long pantryItemId,

            @NotNull(message = "Quantity to deduct is required")
            @DecimalMin(value = "0.001", message = "Deduction quantity must be greater than zero")
            BigDecimal quantityToDeduct
    ) {
    }
}
