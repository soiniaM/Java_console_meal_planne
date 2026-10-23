package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;

public class RecipeRepository implements IRecipeRepository{
    @Override
    public Optional<Recipe> findById(int recipeId) {
        return Optional.empty();
    }
}
