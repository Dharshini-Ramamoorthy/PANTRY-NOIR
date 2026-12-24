package com.pantrynoir.cooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "RESCUED_INGREDIENTS")
public class RescuedIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "rescued_ing_seq_gen")
    @SequenceGenerator(name = "rescued_ing_seq_gen", sequenceName = "RESCUED_INGREDIENTS_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COOKING_HISTORY_ID", nullable = false)
    private CookingHistory cookingHistory;

    @Column(name = "PANTRY_ITEM_ID", nullable = false)
    private Long pantryItemId;

    @Column(name = "INGREDIENT_NAME", nullable = false, length = 120)
    private String ingredientName;

    @Column(name = "DISPLAY_NAME", nullable = false, length = 150)
    private String displayName;

    @Column(name = "UNIT", nullable = false, length = 40)
    private String unit;

    @Column(name = "DEDUCTED_QUANTITY", nullable = false, precision = 12, scale = 3)
    private BigDecimal deductedQuantity;

    @Column(name = "REMAINING_QUANTITY", nullable = false, precision = 12, scale = 3)
    private BigDecimal remainingQuantity;

    @Column(name = "MARKED_USED", nullable = false)
    private boolean markedUsed;

    @Column(name = "URGENCY_LEVEL", length = 20)
    private String urgencyLevel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CookingHistory getCookingHistory() { return cookingHistory; }
    public void setCookingHistory(CookingHistory cookingHistory) { this.cookingHistory = cookingHistory; }

    public Long getPantryItemId() { return pantryItemId; }
    public void setPantryItemId(Long pantryItemId) { this.pantryItemId = pantryItemId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getDeductedQuantity() { return deductedQuantity; }
    public void setDeductedQuantity(BigDecimal deductedQuantity) { this.deductedQuantity = deductedQuantity; }

    public BigDecimal getRemainingQuantity() { return remainingQuantity; }
    public void setRemainingQuantity(BigDecimal remainingQuantity) { this.remainingQuantity = remainingQuantity; }

    public boolean isMarkedUsed() { return markedUsed; }
    public void setMarkedUsed(boolean markedUsed) { this.markedUsed = markedUsed; }

    public String getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(String urgencyLevel) { this.urgencyLevel = urgencyLevel; }
}
