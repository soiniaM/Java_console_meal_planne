package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Ingredient;

public interface IingredientService {
    Ingredient save(Ingredient ingredient);
    void removeIngredientsByRecipeId(int recipeId);
}
