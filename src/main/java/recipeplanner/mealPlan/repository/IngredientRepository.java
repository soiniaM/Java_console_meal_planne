package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.IngredientCsvManager;
import recipeplanner.mealPlan.model.Ingredient;

import java.util.List;

public class IngredientRepository implements IingredientRepository {

    private final IngredientCsvManager ingredientCsvManager= new IngredientCsvManager();
    private static IingredientRepository instance;

    private IngredientRepository() {}

    public static IingredientRepository getInstance() {
        if (instance == null) {
            instance = new IngredientRepository();
        }
        return instance;
    }

    @Override
    public Ingredient save(Ingredient ingredient) {
        ingredientCsvManager.writeIngredientInFile(ingredient);
        AppData.ingredients.add(ingredient);
        ;return null;
    }

    @Override
    public void removeIngredientsByRecipeId(int recipeId) {
        ingredientCsvManager.removeIngredientsByRecipeId(recipeId);
        AppData.ingredients.removeIf(
                ingredient -> ingredient.getRecipeId()==recipeId);
        System.out.println("Recipe with id "+ recipeId + "was successfully removed");

    }

    @Override
    public List<Ingredient> findIngredientByRecipeId(int recipeId) {
   return  AppData.ingredients.stream()
                .filter(ingredient -> ingredient.getRecipeId()==recipeId)
                .toList();
    }

    @Override
    public List<Ingredient> findAll() {
        return AppData.ingredients;
    }

}