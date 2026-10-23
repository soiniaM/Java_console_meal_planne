package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;

public interface IRecipeRepository {

    Optional<Recipe>findById(int recipeId);
}
