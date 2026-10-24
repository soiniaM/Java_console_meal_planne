package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;

import java.util.Optional;

public class RecipeService  implements IRecipeService{
    private final IRecipeRepository recipeRepository = new RecipeRepository();

    @Override
    public Recipe createRecipe(Recipe recipe) {
        recipeRepository.save(recipe);
        return recipe;
    }

    @Override
    public void delete(int recipeId) {
        Optional<Recipe>foundRecipe = Optional.of(recipeRepository
                .findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(
                        "Recipe not found with ID: " + recipeId)));

            recipeRepository.delete(foundRecipe.get());
    }

    @Override
    public Recipe getRecipeByName(String name) {
       return recipeRepository.findByName(name)
               .orElseThrow(()->new RecipeNotFoundException(
                       "Recipe not found with Name: " + name
               ));
    }
}