package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;

import java.time.LocalDate;
import java.util.List;

public interface IMealPlanService {
     MealPlan save(LocalDate date, int recipeId, MealType mealType);
     List<MealPlan> findBySingleDate(LocalDate date);
     List<MealPlan> findByDatesInterval(LocalDate startDate, LocalDate endDate);
    void delete(LocalDate date, int recipeId, MealType mealType);
}
