package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.MealPlanCsvManager;
import recipeplanner.mealPlan.model.MealPlan;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class MealPlanRepository implements IMealPlanRepository {
    private final MealPlanCsvManager mealPlanCsvManager  = MealPlanCsvManager.getInstance();
    private static MealPlanRepository instance;

    private MealPlanRepository() {}

    public static IMealPlanRepository getInstance() {
        if (instance==null){
            instance = new MealPlanRepository();
        }
        return instance;
    }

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
        List<MealPlan> matchingMeals = AppData.mealPlans.stream()
                .filter(meal -> !meal.getDate().isBefore(startDate))
                .filter(meal -> !meal.getDate().isAfter(endDate))
                .sorted(Comparator.comparing(MealPlan::getDate)
                        .thenComparing(MealPlan::getMealType))
                .toList();

        if (matchingMeals.isEmpty()) {
            System.out.println("No meals planned for this date interval.");
            return List.of();
        }
        return  matchingMeals;
    }

    @Override
    public void delete(MealPlan mealPlan) {
        mealPlanCsvManager.removeMealPlanFromFile(mealPlan.getMealPlanId());
        AppData.mealPlans.remove(mealPlan);
    }

}