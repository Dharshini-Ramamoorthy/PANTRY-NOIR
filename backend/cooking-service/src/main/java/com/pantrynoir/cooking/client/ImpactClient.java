package com.pantrynoir.cooking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "impact-service")
public interface ImpactClient {

    @PostMapping("/api/impact/internal/record-cooking")
    void recordCooking(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody RecordCookingPayload payload
    );

    record RecordCookingPayload(
            String idempotencyKey,
            String mealId,
            String mealName,
            int itemsRescued
    ) {
    }
}
