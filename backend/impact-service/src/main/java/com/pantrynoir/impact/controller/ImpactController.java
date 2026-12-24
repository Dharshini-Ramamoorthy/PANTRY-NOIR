package com.pantrynoir.impact.controller;

import com.pantrynoir.impact.entity.ImpactEvent;
import com.pantrynoir.impact.service.ImpactService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/impact")
public class ImpactController {

    private static final String HEADER_USER_ID = "X-User-Id";
    private final ImpactService impactService;

    public ImpactController(ImpactService impactService) {
        this.impactService = impactService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ImpactService.ImpactSummaryDto> getSummary(
            @RequestHeader(HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(impactService.getSummary(userId));
    }

    @GetMapping("/achievements")
    public ResponseEntity<List<ImpactService.AchievementDto>> getAchievements(
            @RequestHeader(HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(impactService.getAchievements(userId));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ImpactEvent>> getHistory(
            @RequestHeader(HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(impactService.getHistory(userId));
    }

    @PostMapping("/internal/record-cooking")
    public ResponseEntity<Void> recordCooking(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestBody ImpactService.RecordCookingRequest request) {
        impactService.recordCooking(userId, request);
        return ResponseEntity.ok().build();
    }
}
