package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.repository.IingredientRepository;
import recipeplanner.mealPlan.repository.IngredientRepository;

import java.util.List;

public class IngredientService implements IingredientService{

    private final IingredientRepository ingredientRepository =  IngredientRepository.getInstance();

    @Override
    public Ingredient save(Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @Override
    public void removeIngredientsByRecipeId(int recipeId){
        ingredientRepository.removeIngredientsByRecipeId(recipeId);
    }

    @Override
    public List<Ingredient> findIngredientByRecipeId(int recipeId) {
        return ingredientRepository.findIngredientByRecipeId(recipeId);
    }

}