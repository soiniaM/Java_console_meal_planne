package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.IngredientCsvManager;
import recipeplanner.mealPlan.infrastructure.RecipeCsvManager;
import recipeplanner.mealPlan.model.Recipe;

import java.util.Optional;

public class RecipeRepository implements IRecipeRepository{

    private static IRecipeRepository instance;
    private final IingredientRepository ingredientRepository = IngredientRepository.getInstance();
    private final RecipeCsvManager recipeCsvManager= RecipeCsvManager.getInstance();

    private RecipeRepository() {}

    public static IRecipeRepository getInstance() {
        if (instance==null){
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
    public  Optional<Recipe> findByName(String name) {
        return   AppData.recipes.stream()
                .filter(recipe -> recipe.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}