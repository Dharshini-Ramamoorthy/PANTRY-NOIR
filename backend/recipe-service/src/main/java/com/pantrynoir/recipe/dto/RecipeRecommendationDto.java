package com.pantrynoir.recipe.dto;

import java.util.List;

public record RecipeRecommendationDto(
        String mealId,
        String mealName,
        String category,
        String cuisine,
        String instructions,
        String thumbnail,
        String sourceUrl,
        String youtubeUrl,
        int recipeScore,
        int matchedCount,
        int criticalCount,
        int warningCount,
        int freshCount,
        String mostUrgentIngredient,
        List<MatchedIngredientDto> matchedIngredients,
        List<MissingIngredientDto> missingIngredients
) {
    public record MatchedIngredientDto(
            Long pantryItemId,
            String name,
            String normalizedName,
            String measure,
            String urgencyLevel,
            long daysRemaining,
            int points,
            String availableQuantity,
            String availableUnit
    ) {
    }

    public record MissingIngredientDto(
            String name,
            String measure
    ) {
    }
}
