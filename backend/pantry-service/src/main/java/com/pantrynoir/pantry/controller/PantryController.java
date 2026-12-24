package com.pantrynoir.pantry.controller;

import com.pantrynoir.pantry.dto.*;
import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.entity.UrgencyLevel;
import com.pantrynoir.pantry.service.PantryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pantry")
public class PantryController {

    private static final String HEADER_USER_ID = "X-User-Id";
    private final PantryService pantryService;

    public PantryController(PantryService pantryService) {
        this.pantryService = pantryService;
    }

    @PostMapping
    public ResponseEntity<PantryItemResponse> addItem(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @Valid @RequestBody PantryItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pantryService.addItem(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<PantryItemResponse>> getItems(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestParam(required = false, defaultValue = "ACTIVE") PantryStatus status,
            @RequestParam(required = false) UrgencyLevel urgency,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(pantryService.getItems(userId, status, urgency, search));
    }

    @GetMapping("/urgent")
    public ResponseEntity<List<PantryItemResponse>> getUrgentItems(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestParam(defaultValue = "3") int limit) {
        return ResponseEntity.ok(pantryService.getUrgentItems(userId, limit));
    }

    @GetMapping("/summary")
    public ResponseEntity<PantrySummaryResponse> getSummary(
            @RequestHeader(HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(pantryService.getSummary(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PantryItemResponse> getItemById(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(pantryService.getItemById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PantryItemResponse> updateItem(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable Long id,
            @Valid @RequestBody PantryItemUpdateRequest request) {
        return ResponseEntity.ok(pantryService.updateItem(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable Long id) {
        pantryService.deleteItem(userId, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/internal/deduct")
    public ResponseEntity<DeductionResultResponse> deductIngredients(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @Valid @RequestBody DeductIngredientsRequest request) {
        return ResponseEntity.ok(pantryService.deductIngredients(userId, request));
    }

    @PostMapping("/internal/restore")
    public ResponseEntity<Void> restoreIngredients(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestBody DeductionResultResponse snapshot) {
        pantryService.restoreIngredients(userId, snapshot);
        return ResponseEntity.ok().build();
    }
}
