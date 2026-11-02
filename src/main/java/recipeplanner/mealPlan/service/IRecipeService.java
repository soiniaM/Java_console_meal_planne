package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;
import java.util.Set;

public interface IRecipeService {

    Recipe createRecipe(String name, String description, int service);

    void delete(int recipeId);

    Recipe getRecipeByName(String name);

    Set<Recipe> findAll();

    void update(Recipe recipe);

    Optional<Recipe>findById(int recipeId);
}