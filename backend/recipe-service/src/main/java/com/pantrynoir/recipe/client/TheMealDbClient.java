package com.pantrynoir.recipe.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.pantrynoir.recipe.document.RecipeDocument;
import com.pantrynoir.recipe.util.IngredientMatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class TheMealDbClient {

    private static final Logger log = LoggerFactory.getLogger(TheMealDbClient.class);
    private final RestClient restClient;

    public TheMealDbClient(RestClient mealDbRestClient) {
        this.restClient = mealDbRestClient;
    }

    public List<String> filterMealIdsByIngredient(String ingredient) {
        List<String> mealIds = new ArrayList<>();
        try {
            JsonNode root = restClient.get()
                    .uri("/filter.php?i={ingredient}", ingredient)
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null && root.hasNonNull("meals") && root.get("meals").isArray()) {
                for (JsonNode meal : root.get("meals")) {
                    if (meal.hasNonNull("idMeal")) {
                        mealIds.add(meal.get("idMeal").asText());
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("TheMealDB filter by ingredient '{}' failed: {}", ingredient, ex.getMessage());
        }
        return mealIds;
    }

    public List<String> filterMealIdsByCategory(String category) {
        List<String> mealIds = new ArrayList<>();
        try {
            JsonNode root = restClient.get()
                    .uri("/filter.php?c={category}", category)
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null && root.hasNonNull("meals") && root.get("meals").isArray()) {
                for (JsonNode meal : root.get("meals")) {
                    if (meal.hasNonNull("idMeal")) {
                        mealIds.add(meal.get("idMeal").asText());
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("TheMealDB filter by category '{}' failed: {}", category, ex.getMessage());
        }
        return mealIds;
    }

    public List<String> fetchCategories() {
        List<String> categories = new ArrayList<>();
        try {
            JsonNode root = restClient.get()
                    .uri("/list.php?c=list")
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null && root.hasNonNull("meals") && root.get("meals").isArray()) {
                for (JsonNode node : root.get("meals")) {
                    if (node.hasNonNull("strCategory")) {
                        categories.add(node.get("strCategory").asText());
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("TheMealDB categories lookup failed: {}", ex.getMessage());
        }
        return categories;
    }

    public Optional<RecipeDocument> lookupMealById(String mealId) {
        try {
            JsonNode root = restClient.get()
                    .uri("/lookup.php?i={id}", mealId)
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null && root.hasNonNull("meals") && root.get("meals").isArray() && !root.get("meals").isEmpty()) {
                return Optional.of(mapToDocument(root.get("meals").get(0)));
            }
        } catch (Exception ex) {
            log.warn("TheMealDB lookup for mealId '{}' failed: {}", mealId, ex.getMessage());
        }
        return Optional.empty();
    }

    public List<RecipeDocument> searchMealsByName(String query) {
        List<RecipeDocument> results = new ArrayList<>();
        try {
            JsonNode root = restClient.get()
                    .uri("/search.php?s={query}", query)
                    .retrieve()
                    .body(JsonNode.class);
            if (root != null && root.hasNonNull("meals") && root.get("meals").isArray()) {
                for (JsonNode node : root.get("meals")) {
                    results.add(mapToDocument(node));
                }
            }
        } catch (Exception ex) {
            log.warn("TheMealDB search for '{}' failed: {}", query, ex.getMessage());
        }
        return results;
    }

    private RecipeDocument mapToDocument(JsonNode meal) {
        RecipeDocument doc = new RecipeDocument();
        doc.setMealId(text(meal, "idMeal"));
        doc.setMealName(text(meal, "strMeal"));
        doc.setCategory(text(meal, "strCategory"));
        doc.setCuisine(text(meal, "strArea"));
        doc.setInstructions(text(meal, "strInstructions"));
        doc.setThumbnail(text(meal, "strMealThumb"));
        doc.setSourceUrl(text(meal, "strSource"));
        doc.setYoutubeUrl(text(meal, "strYoutube"));
        doc.setLastFetchedAt(LocalDateTime.now());

        List<RecipeDocument.RecipeIngredient> ingredients = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            String ingName = text(meal, "strIngredient" + i);
            if (ingName != null && !ingName.isBlank()) {
                String measure = text(meal, "strMeasure" + i);
                ingredients.add(new RecipeDocument.RecipeIngredient(
                        ingName.trim(),
                        IngredientMatcher.normalize(ingName),
                        measure != null ? measure.trim() : ""
                ));
            }
        }
        doc.setIngredients(ingredients);
        return doc;
    }

    private String text(JsonNode node, String field) {
        if (node.hasNonNull(field)) {
            String value = node.get(field).asText();
            return value == null ? null : value.trim();
        }
        return null;
    }
}
