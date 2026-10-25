package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.exceptions.RecipeAlreadyExistsException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;

import java.util.Optional;

public class RecipeService  implements IRecipeService{
    private final IRecipeRepository recipeRepository;

    public RecipeService(IRecipeRepository recipeRepository) {

        this.recipeRepository = recipeRepository;
    }

    @Override
    public Recipe createRecipe(String name,String description, int service) {
        Optional<Recipe> existingRecipe =recipeRepository.findByName(name);
        if(existingRecipe.isPresent()){
            throw  new RecipeAlreadyExistsException("A recipe with the name " + name +  " already exists.");
        }
        return recipeRepository.save(new Recipe(name,service,description));
    }

    @Override
    public void delete(int recipeId) {
      Recipe foundRecipe =recipeRepository
                .findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(
                        "Recipe not found with ID: " + recipeId));

            recipeRepository.delete(foundRecipe);
    }

    @Override
    public Recipe getRecipeByName(String name) {
       return recipeRepository.findByName(name)
               .orElseThrow(()->new RecipeNotFoundException(
                       "Recipe not found with Name: " + name
               ));
    }
}