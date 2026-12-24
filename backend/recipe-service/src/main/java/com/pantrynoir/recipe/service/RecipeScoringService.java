package com.pantrynoir.recipe.service;

import com.pantrynoir.recipe.document.RecipeDocument;
import com.pantrynoir.recipe.dto.PantryItemDto;
import com.pantrynoir.recipe.dto.RecipeRecommendationDto;
import com.pantrynoir.recipe.util.IngredientMatcher;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecipeScoringService {

    public static final int CRITICAL_POINTS = 10;
    public static final int WARNING_POINTS = 5;
    public static final int FRESH_POINTS = 1;

    public RecipeRecommendationDto scoreRecipe(RecipeDocument recipe, List<PantryItemDto> activePantry) {
        List<RecipeRecommendationDto.MatchedIngredientDto> matched = new ArrayList<>();
        List<RecipeRecommendationDto.MissingIngredientDto> missing = new ArrayList<>();
        Set<String> alreadyMatchedCanonical = new HashSet<>();

        int totalScore = 0;
        int criticalCount = 0;
        int warningCount = 0;
        int freshCount = 0;
        String mostUrgentName = null;
        long lowestDays = Long.MAX_VALUE;

        for (RecipeDocument.RecipeIngredient ing : recipe.getIngredients()) {
            PantryItemDto bestMatch = findBestPantryMatch(ing.getNormalizedName(), activePantry);

            if (bestMatch != null) {
                String canonical = IngredientMatcher.canonicalize(ing.getNormalizedName());
                if (alreadyMatchedCanonical.add(canonical)) {
                    int pts = urgencyPoints(bestMatch.daysRemaining());
                    totalScore += pts;

                    if (bestMatch.daysRemaining() <= 1) {
                        criticalCount++;
                    } else if (bestMatch.daysRemaining() <= 3) {
                        warningCount++;
                    } else {
                        freshCount++;
                    }

                    if (bestMatch.daysRemaining() < lowestDays) {
                        lowestDays = bestMatch.daysRemaining();
                        mostUrgentName = bestMatch.displayName();
                    }

                    matched.add(new RecipeRecommendationDto.MatchedIngredientDto(
                            bestMatch.id(),
                            bestMatch.displayName(),
                            bestMatch.ingredientName(),
                            ing.getMeasure(),
                            bestMatch.urgencyLevel(),
                            bestMatch.daysRemaining(),
                            pts,
                            bestMatch.quantity() != null ? bestMatch.quantity().stripTrailingZeros().toPlainString() : "",
                            bestMatch.unit()
                    ));
                }
            } else {
                missing.add(new RecipeRecommendationDto.MissingIngredientDto(ing.getRawName(), ing.getMeasure()));
            }
        }

        // Sort matched ingredients by urgency (fewest days remaining first)
        matched.sort(Comparator.comparingLong(RecipeRecommendationDto.MatchedIngredientDto::daysRemaining));

        return new RecipeRecommendationDto(
                recipe.getMealId(),
                recipe.getMealName(),
                recipe.getCategory(),
                recipe.getCuisine(),
                recipe.getInstructions(),
                recipe.getThumbnail(),
                recipe.getSourceUrl(),
                recipe.getYoutubeUrl(),
                totalScore,
                matched.size(),
                criticalCount,
                warningCount,
                freshCount,
                mostUrgentName,
                matched,
                missing
        );
    }

    public int urgencyPoints(long daysRemaining) {
        if (daysRemaining <= 1) {
            return CRITICAL_POINTS;
        } else if (daysRemaining <= 3) {
            return WARNING_POINTS;
        }
        return FRESH_POINTS;
    }

    private PantryItemDto findBestPantryMatch(String recipeIngredientNormalized, List<PantryItemDto> pantry) {
        PantryItemDto best = null;
        for (PantryItemDto item : pantry) {
            if (IngredientMatcher.matches(item.ingredientName(), recipeIngredientNormalized)) {
                if (best == null || item.daysRemaining() < best.daysRemaining()) {
                    best = item;
                }
            }
        }
        return best;
    }
}
