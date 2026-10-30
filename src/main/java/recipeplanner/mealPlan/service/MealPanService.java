package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.exceptions.MealNotFoundException;
import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IMealPlanRepository;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.MealPlanRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MealPanService implements IMealPlanService{
   private final IMealPlanRepository mealRepository;
   private final IRecipeRepository recipeRepository ;
    public MealPanService(IMealPlanRepository mealRepository, IRecipeRepository recipeRepository) {
        this.mealRepository = mealRepository;
        this.recipeRepository = recipeRepository;
    }

    @Override
    public MealPlan save(LocalDate date, int recipeId, MealType mealType){
         recipeRepository
                .findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(
                        "Recipe not found with ID: " + recipeId));

            return mealRepository.save(new MealPlan(date, recipeId, mealType));
    }

    @Override
    public List<MealPlan> findBySingleDate(LocalDate date) {
        return mealRepository.findBySingleDate(date);
    }

    @Override
    public List<MealPlan> findByDatesInterval(LocalDate startDate, LocalDate endDate) {
        return mealRepository.findByDatesInterval(startDate,endDate);
    }

    @Override
    public void delete(int mealPlanId) {
        MealPlan mealPlan= mealRepository.findById(mealPlanId)
                .orElseThrow(()->new MealNotFoundException((
                "Meal Plan not found with ID: " + mealPlanId)));
        mealRepository.delete(mealPlan);
    }
}