package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.repository.IingredientRepository;
import recipeplanner.mealPlan.repository.IngredientRepository;

public class IngredientService implements IingredientService{

    private final IingredientRepository ingredientRepository;

    public IngredientService(IingredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public Ingredient save(Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @Override
    public void removeIngredientsByRecipeId(int recipeId){
        ingredientRepository.removeIngredientsByRecipeId(recipeId);
    }

}