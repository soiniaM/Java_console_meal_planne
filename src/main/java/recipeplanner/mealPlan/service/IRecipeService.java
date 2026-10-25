package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Recipe;

public interface IRecipeService {

    Recipe createRecipe(String name,String description, int service);
     void delete(int recipeId);
    Recipe getRecipeByName(String name);
}
