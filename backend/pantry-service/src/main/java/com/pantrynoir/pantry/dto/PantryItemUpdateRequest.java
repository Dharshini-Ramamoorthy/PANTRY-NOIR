package com.pantrynoir.pantry.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PantryItemUpdateRequest(
        @Size(min = 1, max = 150, message = "Ingredient name must be between 1 and 150 characters")
        String name,

        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        BigDecimal quantity,

        @Size(min = 1, max = 40, message = "Unit must be between 1 and 40 characters")
        String unit,

        LocalDate expiryDate
) {
}
