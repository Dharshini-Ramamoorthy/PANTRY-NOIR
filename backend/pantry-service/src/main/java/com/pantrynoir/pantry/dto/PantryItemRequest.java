package com.pantrynoir.pantry.dto;

import com.pantrynoir.pantry.entity.ExpiryPreset;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PantryItemRequest(
        @NotBlank(message = "Ingredient name is required")
        @Size(max = 150, message = "Ingredient name must not exceed 150 characters")
        String name,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        BigDecimal quantity,

        @NotBlank(message = "Unit is required")
        @Size(max = 40, message = "Unit must not exceed 40 characters")
        String unit,

        ExpiryPreset expiryPreset,

        LocalDate expiryDate
) {
}
