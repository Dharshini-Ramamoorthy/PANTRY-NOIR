package com.pantrynoir.pantry.dto;

public record PantrySummaryResponse(
        long totalActive,
        long criticalCount,
        long warningCount,
        long freshCount,
        long totalExpired,
        long totalUsed
) {
}
