package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;

public interface IRecipeRepository {

    Recipe save(Recipe recipe);

    void delete(Recipe recipe);

    Optional<Recipe> findById(int recipeId);

    Optional<Recipe> findByName(String name);
}