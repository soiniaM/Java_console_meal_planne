package recipeplanner.mealPlan.model;

import java.time.LocalDate;

public class MealPlan {
    private int mealPlanId;
    private LocalDate date;
    private int recipeId;
    private MealType mealType;

    public MealPlan(LocalDate date, int recipeId,
                    MealType mealType) {
        this.date = date;
        this.recipeId = recipeId;
        this.mealType = mealType;
    }

    public int getMealPlanId() {
        return mealPlanId;
    }

    public void setMealPlanId(int mealPlanId) {
        this.mealPlanId = mealPlanId;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getRecipeId() {
        return recipeId;
    }

    public MealType getMealType() {
        return mealType;
    }

    @Override
    public String toString() {
        return "MealPlan{" +
                "mealPlanId=" + mealPlanId +
                ", date=" + date +
                ", recipeId=" + recipeId +
                ", mealType=" + mealType +
                '}';
    }
}
