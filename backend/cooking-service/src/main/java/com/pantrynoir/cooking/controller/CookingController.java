package com.pantrynoir.cooking.controller;

import com.pantrynoir.cooking.dto.ConfirmCookingRequest;
import com.pantrynoir.cooking.dto.CookingHistoryResponse;
import com.pantrynoir.cooking.service.CookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cooking")
public class CookingController {

    private static final String HEADER_USER_ID = "X-User-Id";
    private final CookingService cookingService;

    public CookingController(CookingService cookingService) {
        this.cookingService = cookingService;
    }

    @PostMapping("/{mealId}/confirm")
    public ResponseEntity<?> confirmCooking(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable String mealId,
            @Valid @RequestBody ConfirmCookingRequest request) {
        try {
            CookingHistoryResponse response = cookingService.confirmCooking(userId, mealId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "status", 409,
                    "error", "Conflict",
                    "message", ex.getMessage()
            ));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<CookingHistoryResponse>> getHistory(
            @RequestHeader(HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(cookingService.getHistory(userId));
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<CookingHistoryResponse> getHistoryById(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable Long id) {
        return cookingService.getHistoryById(userId, id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
