package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.IngredientCsvManager;
import recipeplanner.mealPlan.model.Ingredient;

public class IngredientRepository implements IingredientRepository {
   private final IngredientCsvManager ingredientCsvManager = new IngredientCsvManager();

    @Override
    public Ingredient save(Ingredient ingredient) {
        ingredientCsvManager.writeIngredientInFile(ingredient);
        AppData.ingredients.add(ingredient);
        ;return null;
    }

    @Override
    public void removeIngredientsByRecipeId(int recipeId) {
        ingredientCsvManager.removeIngredientsByRecipeId(recipeId);
    }
}
