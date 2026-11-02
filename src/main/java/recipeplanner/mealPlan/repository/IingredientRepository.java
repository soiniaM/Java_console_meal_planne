package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.Recipe;

import java.util.List;
import java.util.Set;

public interface IingredientRepository {

    Ingredient save(Ingredient ingredient);
   void removeIngredientsByRecipeId(int recipeId);
   List<Ingredient> findIngredientByRecipeId(int recipeId);
   List<Ingredient> findAll();
}
