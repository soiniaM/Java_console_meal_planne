package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Recipe;

public interface IRecipeService {

    Recipe createRecipe(Recipe recipe);
     void delete(int recipeId);
    Recipe getRecipeByName(String name);
}
