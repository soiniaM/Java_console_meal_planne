package recipeplanner.mealPlan.infrastructure.ai.dto;

import java.time.LocalDate;

public class AIMealPlanItem {

    private LocalDate date;
    private int recipeId;
    private String meal_type;

    public AIMealPlanItem() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }

    public String getMeal_type() {
        return meal_type;
    }

    public void setMeal_type(String meal_type) {
        this.meal_type = meal_type;
    }
}