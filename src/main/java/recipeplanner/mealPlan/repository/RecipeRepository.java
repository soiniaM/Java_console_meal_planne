package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.IngredientCsvManager;
import recipeplanner.mealPlan.infrastructure.RecipeCsvManager;
import recipeplanner.mealPlan.model.Recipe;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class RecipeRepository implements IRecipeRepository {

    private static IRecipeRepository instance;
    private final IingredientRepository ingredientRepository = IngredientRepository.getInstance();
    private final RecipeCsvManager recipeCsvManager = new  RecipeCsvManager();

    private RecipeRepository() {
    }

    public static IRecipeRepository getInstance() {
        if (instance == null) {
            instance = new RecipeRepository();
        }
        return instance;
    }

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
    public Optional<Recipe> findByName(String name) {
        return AppData.recipes.stream()
                .filter(recipe -> recipe.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public Set<Recipe> findAll() {
        return AppData.recipes;
    }

    @Override
    public void update(Recipe updatedRecipe) {
        // 1. Find the existing recipe by ID
        Recipe existingRecipe = AppData.recipes.stream()
                .filter(recipe ->
                        recipe.getRecipeId() == updatedRecipe.getRecipeId())
                .findFirst()
                .orElseThrow(() -> new RecipeNotFoundException(
                        "Recipe not found: " + updatedRecipe.getRecipeId()
                ));

        // 2. Remove the old recipe before replacing it
        AppData.recipes.remove(existingRecipe);

        // 3. Add the updated recipe
        AppData.recipes.add(updatedRecipe);

        // 4. Persist the complete set to the CSV file
        recipeCsvManager.saveAllRecipes(new HashSet<>(AppData.recipes));
    }
}