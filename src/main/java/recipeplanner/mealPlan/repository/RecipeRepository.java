package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.RecipeCsvManager;
import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;

public class RecipeRepository implements IRecipeRepository{
   private final RecipeCsvManager recipeCsvManager = new RecipeCsvManager();
   private final IingredientRepository ingredientRepository = new IngredientRepository();

    @Override
    public Recipe save(Recipe recipe) {
        //save imply writing in file and updating the static collection
        recipeCsvManager.writeRecipeInFile(recipe);
        AppData.recipes.add(recipe);
        return recipe;
    }

    @Override
    public void delete(Recipe recipe) {
        // remove corresponding ingredient
        ingredientRepository.removeIngredientsByRecipeId(recipe.getRecipeId());
        recipeCsvManager.removeRecipeFromFile(recipe.getRecipeId());
        AppData.recipes.remove(recipe);
    }

    @Override
    public Optional<Recipe> findById(int recipeId) {
        return AppData.recipes.stream()
                .filter(recipe -> recipe.getRecipeId() == recipeId)
                .findFirst();
    }

    @Override
    public  Optional<Recipe> findByName(String name) {
        return   AppData.recipes.stream()
                .filter(recipe -> recipe.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}