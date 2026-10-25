package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.MealPlan;

import java.time.LocalDate;
import java.util.List;

public interface IMealPlanRepository {

    MealPlan save(MealPlan mealPlan);
    List<MealPlan> findBySingleDate(LocalDate date);
    List<MealPlan>  findByDatesInterval(LocalDate startDate,LocalDate endDate);

    void delete(MealPlan mealPlan);

}
