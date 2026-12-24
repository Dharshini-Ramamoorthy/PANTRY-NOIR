package com.pantrynoir.recipe.service;

import com.pantrynoir.recipe.document.RecipeDocument;
import com.pantrynoir.recipe.dto.PantryItemDto;
import com.pantrynoir.recipe.dto.RecipeRecommendationDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecipeScoringServiceTest {

    private final RecipeScoringService scoringService = new RecipeScoringService();

    @Test
    void calculatesWeightedUrgencyScoreAccordingToSpecification() {
        // Spinach (1 day = 10) + Chicken (2 days = 5) + Milk (5 days = 1) => 16
        List<PantryItemDto> pantry = List.of(
                new PantryItemDto(1L, 1L, "spinach", "Spinach", new BigDecimal("200"), "g",
                        LocalDate.now().plusDays(1), 1, "CRITICAL", "ACTIVE"),
                new PantryItemDto(2L, 1L, "chicken", "Chicken", new BigDecimal("500"), "g",
                        LocalDate.now().plusDays(2), 2, "WARNING", "ACTIVE"),
                new PantryItemDto(3L, 1L, "milk", "Milk", new BigDecimal("1"), "l",
                        LocalDate.now().plusDays(5), 5, "FRESH", "ACTIVE")
        );

        RecipeDocument recipeA = new RecipeDocument();
        recipeA.setMealId("100");
        recipeA.setMealName("Creamy Spinach Chicken");
        recipeA.setIngredients(List.of(
                new RecipeDocument.RecipeIngredient("Fresh Spinach", "spinach", "200g"),
                new RecipeDocument.RecipeIngredient("Chicken", "chicken", "300g"),
                new RecipeDocument.RecipeIngredient("Milk", "milk", "250ml"),
                new RecipeDocument.RecipeIngredient("Garlic", "garlic", "2 cloves")
        ));

        RecipeDocument recipeB = new RecipeDocument();
        recipeB.setMealId("101");
        recipeB.setMealName("Milk Bread");
        recipeB.setIngredients(List.of(
                new RecipeDocument.RecipeIngredient("Milk", "milk", "200ml"),
                new RecipeDocument.RecipeIngredient("Flour", "flour", "400g")
        ));

        RecipeRecommendationDto scoreA = scoringService.scoreRecipe(recipeA, pantry);
        RecipeRecommendationDto scoreB = scoringService.scoreRecipe(recipeB, pantry);

        assertEquals(16, scoreA.recipeScore());
        assertEquals(3, scoreA.matchedCount());
        assertEquals(1, scoreA.criticalCount());
        assertEquals(1, scoreA.warningCount());
        assertEquals(1, scoreA.freshCount());
        assertEquals(1, scoreA.missingIngredients().size());
        assertEquals("Spinach", scoreA.mostUrgentIngredient());

        assertEquals(1, scoreB.recipeScore());
        assertTrue(scoreA.recipeScore() > scoreB.recipeScore());
    }
}
