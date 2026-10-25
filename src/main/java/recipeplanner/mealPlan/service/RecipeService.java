package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;

import java.util.Optional;

public class RecipeService  implements IRecipeService{
    private final IRecipeRepository recipeRepository = RecipeRepository.getInstance();

    @Override
    public Recipe createRecipe(String name,String description, int service) {
        return recipeRepository.save(new Recipe(name,service,description));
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