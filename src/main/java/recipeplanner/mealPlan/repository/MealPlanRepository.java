package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.exceptions.MealNotFoundException;
import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.MealPlanCsvManager;
import recipeplanner.mealPlan.model.MealPlan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MealPlanRepository implements IMealPlanRepository {
    private final MealPlanCsvManager mealPlanCsvManager  = MealPlanCsvManager.getInstance();
    private static MealPlanRepository instance;

    private MealPlanRepository() {}
/*
    public static IMealPlanRepository getInstance() {
        if (instance==null){
            instance = new MealPlanRepository();
        }
        return instance;
    }

 */

    @Override
    public MealPlan save(MealPlan mealPlan) {
        mealPlanCsvManager.writeMealPlanInFile(mealPlan);
        AppData.mealPlans.add(mealPlan);
        return mealPlan;
    }

    @Override
    public List<MealPlan> findBySingleDate(LocalDate date) {
        return AppData.mealPlans.stream()
                .filter(mealPlan -> mealPlan.getDate().equals(date))
                .toList();
    }

    @Override
    public List<MealPlan> findByDatesInterval(LocalDate startDate, LocalDate endDate) {
        List<MealPlan> matchingMeals = new ArrayList<>();
        matchingMeals = AppData.mealPlans.stream()
                .filter(meal -> !meal.getDate().isBefore(startDate))
                .filter(meal -> !meal.getDate().isAfter(endDate))
                .sorted(Comparator.comparing(MealPlan::getDate)
                        .thenComparing(MealPlan::getMealType))
                .toList();
        return  matchingMeals;
    }

    @Override
    public Optional<MealPlan> findById(int mealPlanId) {
        return AppData.mealPlans.stream()
                .filter(mealPlan -> mealPlan.getMealPlanId()==mealPlanId)
                .findFirst();
    }

    @Override
    public void delete( MealPlan mealPlan) {
        mealPlanCsvManager.removeMealPlanFromFile(mealPlan.getMealPlanId());
        AppData.mealPlans.remove(mealPlan);
    }

}