package ro.upt.cafe.command.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "recipe_lines")
public class RecipeLine {

    @Id
    private String recipeLineId;

    private String menuItemId;

    @Enumerated(EnumType.STRING)
    private IngredientCategory category;

    private double quantityPerCup; // grams or ml per single cup

    public RecipeLine() {}

    public String getRecipeLineId() { return recipeLineId; }
    public void setRecipeLineId(String recipeLineId) { this.recipeLineId = recipeLineId; }
    public String getMenuItemId() { return menuItemId; }
    public void setMenuItemId(String menuItemId) { this.menuItemId = menuItemId; }
    public IngredientCategory getCategory() { return category; }
    public void setCategory(IngredientCategory category) { this.category = category; }
    public double getQuantityPerCup() { return quantityPerCup; }
    public void setQuantityPerCup(double quantityPerCup) { this.quantityPerCup = quantityPerCup; }
}