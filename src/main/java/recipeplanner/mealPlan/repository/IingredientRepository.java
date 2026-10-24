package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.Ingredient;

public interface IingredientRepository {

    Ingredient save(Ingredient ingredient);
   void removeIngredientsByRecipeId(int recipeId);
}
