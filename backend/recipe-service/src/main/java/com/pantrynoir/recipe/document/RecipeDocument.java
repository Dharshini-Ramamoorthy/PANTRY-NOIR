package com.pantrynoir.recipe.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "recipes")
public class RecipeDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String mealId;

    private String mealName;
    private String category;
    private String cuisine;
    private String instructions;
    private String thumbnail;
    private List<RecipeIngredient> ingredients = new ArrayList<>();
    private String sourceUrl;
    private String youtubeUrl;
    private LocalDateTime lastFetchedAt;

    public static class RecipeIngredient {
        private String rawName;
        private String normalizedName;
        private String measure;

        public RecipeIngredient() {
        }

        public RecipeIngredient(String rawName, String normalizedName, String measure) {
            this.rawName = rawName;
            this.normalizedName = normalizedName;
            this.measure = measure;
        }

        public String getRawName() { return rawName; }
        public void setRawName(String rawName) { this.rawName = rawName; }

        public String getNormalizedName() { return normalizedName; }
        public void setNormalizedName(String normalizedName) { this.normalizedName = normalizedName; }

        public String getMeasure() { return measure; }
        public void setMeasure(String measure) { this.measure = measure; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMealId() { return mealId; }
    public void setMealId(String mealId) { this.mealId = mealId; }

    public String getMealName() { return mealName; }
    public void setMealName(String mealName) { this.mealName = mealName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public List<RecipeIngredient> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredient> ingredients) { this.ingredients = ingredients; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public String getYoutubeUrl() { return youtubeUrl; }
    public void setYoutubeUrl(String youtubeUrl) { this.youtubeUrl = youtubeUrl; }

    public LocalDateTime getLastFetchedAt() { return lastFetchedAt; }
    public void setLastFetchedAt(LocalDateTime lastFetchedAt) { this.lastFetchedAt = lastFetchedAt; }
}
