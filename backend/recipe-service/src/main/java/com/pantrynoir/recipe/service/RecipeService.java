package com.pantrynoir.recipe.service;

import com.pantrynoir.recipe.client.PantryServiceClient;
import com.pantrynoir.recipe.client.TheMealDbClient;
import com.pantrynoir.recipe.document.RecipeDocument;
import com.pantrynoir.recipe.dto.PantryItemDto;
import com.pantrynoir.recipe.dto.RecipeRecommendationDto;
import com.pantrynoir.recipe.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecipeService {

    private static final Logger log = LoggerFactory.getLogger(RecipeService.class);
    private static final int MAX_URGENT_QUERY_INGREDIENTS = 5;
    private static final int MAX_CANDIDATE_MEALS = 24;

    private final RecipeRepository recipeRepository;
    private final TheMealDbClient mealDbClient;
    private final PantryServiceClient pantryServiceClient;
    private final RecipeScoringService scoringService;

    public RecipeService(
            RecipeRepository recipeRepository,
            TheMealDbClient mealDbClient,
            PantryServiceClient pantryServiceClient,
            RecipeScoringService scoringService) {
        this.recipeRepository = recipeRepository;
        this.mealDbClient = mealDbClient;
        this.pantryServiceClient = pantryServiceClient;
        this.scoringService = scoringService;
    }

    public List<RecipeRecommendationDto> getRecommendations(Long userId, String category, int limit) {
        List<PantryItemDto> activePantry = fetchActivePantry(userId);
        List<PantryItemDto> sortedByUrgency = activePantry.stream()
                .sorted(Comparator.comparingLong(PantryItemDto::daysRemaining))
                .toList();

        // Deduplicated candidate meal IDs preserving discovery order
        Set<String> candidateIds = new LinkedHashSet<>();

        // Query TheMealDB using the most urgent ingredients
        sortedByUrgency.stream()
                .limit(MAX_URGENT_QUERY_INGREDIENTS)
                .forEach(item -> {
                    if (candidateIds.size() < MAX_CANDIDATE_MEALS) {
                        String query = item.ingredientName().replace(' ', '_');
                        candidateIds.addAll(mealDbClient.filterMealIdsByIngredient(query));
                    }
                });

        // If user filtered by a supported category, also pull from TheMealDB category filter
        if (category != null && !category.isBlank() && !category.equalsIgnoreCase("All")) {
            Set<String> categoryIds = new HashSet<>(mealDbClient.filterMealIdsByCategory(category.trim()));
            if (!categoryIds.isEmpty()) {
                candidateIds.retainAll(categoryIds);
                if (candidateIds.isEmpty()) {
                    candidateIds.addAll(categoryIds);
                }
            }
        }

        // Retrieve full recipe details (MongoDB cache first, then TheMealDB)
        List<RecipeDocument> recipes = new ArrayList<>();
        for (String mealId : candidateIds) {
            if (recipes.size() >= MAX_CANDIDATE_MEALS) {
                break;
            }
            getOrFetchRecipe(mealId).ifPresent(recipes::add);
        }

        // If pantry is empty or TheMealDB returned nothing, fall back strictly to real cached recipes
        if (recipes.isEmpty() && category != null && !category.isBlank() && !category.equalsIgnoreCase("All")) {
            recipes.addAll(recipeRepository.findByCategoryIgnoreCase(category.trim()));
        }

        return recipes.stream()
                .filter(r -> category == null || category.isBlank() || category.equalsIgnoreCase("All")
                        || (r.getCategory() != null && r.getCategory().equalsIgnoreCase(category.trim())))
                .map(r -> scoringService.scoreRecipe(r, activePantry))
                .sorted(Comparator
                        .comparingInt(RecipeRecommendationDto::recipeScore).reversed()
                        .thenComparing(Comparator.comparingInt(RecipeRecommendationDto::matchedCount).reversed())
                        .thenComparing(RecipeRecommendationDto::mealName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .limit(Math.max(1, limit))
                .toList();
    }

    public Optional<RecipeRecommendationDto> getRecipeDetail(Long userId, String mealId) {
        List<PantryItemDto> activePantry = fetchActivePantry(userId);
        return getOrFetchRecipe(mealId).map(doc -> scoringService.scoreRecipe(doc, activePantry));
    }

    public List<RecipeRecommendationDto> searchRecipes(Long userId, String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        List<PantryItemDto> activePantry = fetchActivePantry(userId);
        List<RecipeDocument> fetched = mealDbClient.searchMealsByName(query.trim());

        Map<String, RecipeDocument> unique = new LinkedHashMap<>();
        for (RecipeDocument doc : fetched) {
            if (doc.getMealId() != null) {
                RecipeDocument saved = recipeRepository.findByMealId(doc.getMealId())
                        .orElseGet(() -> recipeRepository.save(doc));
                unique.putIfAbsent(saved.getMealId(), saved);
            }
        }
        if (unique.isEmpty()) {
            recipeRepository.findByMealNameContainingIgnoreCase(query.trim())
                    .forEach(doc -> unique.putIfAbsent(doc.getMealId(), doc));
        }

        return unique.values().stream()
                .map(doc -> scoringService.scoreRecipe(doc, activePantry))
                .sorted(Comparator.comparingInt(RecipeRecommendationDto::recipeScore).reversed())
                .toList();
    }

    public List<String> getCategories() {
        List<String> categories = mealDbClient.fetchCategories();
        if (categories.isEmpty()) {
            return List.of("Chicken", "Seafood", "Vegetarian", "Dessert", "Pasta", "Beef", "Side");
        }
        return categories;
    }

    private Optional<RecipeDocument> getOrFetchRecipe(String mealId) {
        Optional<RecipeDocument> cached = recipeRepository.findByMealId(mealId);
        if (cached.isPresent()) {
            return cached;
        }
        Optional<RecipeDocument> fetched = mealDbClient.lookupMealById(mealId);
        fetched.ifPresent(recipeRepository::save);
        return fetched;
    }

    private List<PantryItemDto> fetchActivePantry(Long userId) {
        if (userId == null) {
            return List.of();
        }
        try {
            List<PantryItemDto> items = pantryServiceClient.getActivePantryItems(userId, "ACTIVE");
            return items != null ? items : List.of();
        } catch (Exception ex) {
            log.warn("Could not fetch active pantry from pantry-service for user {}: {}", userId, ex.getMessage());
            return List.of();
        }
    }
}
