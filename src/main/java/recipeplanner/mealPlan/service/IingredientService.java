package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.Ingredient;

import java.util.List;

public interface IingredientService {
    Ingredient save(Ingredient ingredient);
    void removeIngredientsByRecipeId(int recipeId);

     List<Ingredient> findIngredientByRecipeId(int recipeId);
}
