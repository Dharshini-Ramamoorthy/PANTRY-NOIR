package com.pantrynoir.recipe.controller;

import com.pantrynoir.recipe.dto.RecipeRecommendationDto;
import com.pantrynoir.recipe.service.RecipeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private static final String HEADER_USER_ID = "X-User-Id";
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<RecipeRecommendationDto>> getRecommendations(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestParam(required = false, defaultValue = "All") String category,
            @RequestParam(defaultValue = "18") int limit) {
        return ResponseEntity.ok(recipeService.getRecommendations(userId, category, limit));
    }

    @GetMapping("/{mealId}")
    public ResponseEntity<RecipeRecommendationDto> getRecipeDetail(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @PathVariable String mealId) {
        return recipeService.getRecipeDetail(userId, mealId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(recipeService.getCategories());
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecipeRecommendationDto>> searchRecipes(
            @RequestHeader(HEADER_USER_ID) Long userId,
            @RequestParam String query) {
        return ResponseEntity.ok(recipeService.searchRecipes(userId, query));
    }
}
