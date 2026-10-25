package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.repository.IMealPlanRepository;
import recipeplanner.mealPlan.repository.MealPlanRepository;

import java.time.LocalDate;
import java.util.List;

public class MealPanService implements IMealPlanService{
   private final IMealPlanRepository mealRepository = MealPlanRepository.getInstance();

    @Override
    public MealPlan save(LocalDate date, int recipeId, MealType mealType){
    return mealRepository.save(new MealPlan(date,recipeId,mealType));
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
    public void delete(LocalDate date, int recipeId, MealType mealType) {
        mealRepository.delete(new MealPlan(date,recipeId,mealType));
    }
}