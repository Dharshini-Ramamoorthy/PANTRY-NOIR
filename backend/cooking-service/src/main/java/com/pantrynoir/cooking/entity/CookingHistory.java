package com.pantrynoir.cooking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "COOKING_HISTORY")
public class CookingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cooking_hist_seq_gen")
    @SequenceGenerator(name = "cooking_hist_seq_gen", sequenceName = "COOKING_HISTORY_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "OPERATION_ID", nullable = false)
    private Long operationId;

    @Column(name = "MEAL_ID", nullable = false, length = 40)
    private String mealId;

    @Column(name = "MEAL_NAME", nullable = false, length = 200)
    private String mealName;

    @Column(name = "THUMBNAIL", length = 500)
    private String thumbnail;

    @Column(name = "CUISINE", length = 100)
    private String cuisine;

    @Column(name = "CATEGORY", length = 100)
    private String category;

    @Column(name = "COOKED_AT", nullable = false)
    private LocalDateTime cookedAt;

    @Column(name = "ITEMS_RESCUED", nullable = false)
    private int itemsRescued;

    @OneToMany(mappedBy = "cookingHistory", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RescuedIngredient> rescuedIngredients = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getOperationId() { return operationId; }
    public void setOperationId(Long operationId) { this.operationId = operationId; }

    public String getMealId() { return mealId; }
    public void setMealId(String mealId) { this.mealId = mealId; }

    public String getMealName() { return mealName; }
    public void setMealName(String mealName) { this.mealName = mealName; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDateTime getCookedAt() { return cookedAt; }
    public void setCookedAt(LocalDateTime cookedAt) { this.cookedAt = cookedAt; }

    public int getItemsRescued() { return itemsRescued; }
    public void setItemsRescued(int itemsRescued) { this.itemsRescued = itemsRescued; }

    public List<RescuedIngredient> getRescuedIngredients() { return rescuedIngredients; }
    public void setRescuedIngredients(List<RescuedIngredient> rescuedIngredients) {
        this.rescuedIngredients = rescuedIngredients;
    }
}
