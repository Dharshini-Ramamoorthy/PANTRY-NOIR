package com.pantrynoir.recipe.client;

import com.pantrynoir.recipe.dto.PantryItemDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "pantry-service")
public interface PantryServiceClient {

    @GetMapping("/api/pantry")
    List<PantryItemDto> getActivePantryItems(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(value = "status", defaultValue = "ACTIVE") String status
    );
}
