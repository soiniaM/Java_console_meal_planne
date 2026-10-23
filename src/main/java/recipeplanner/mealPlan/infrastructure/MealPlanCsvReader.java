package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MealPlanCsvReader {
    private final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/meal_plans.csv");

    public List<MealPlan> loadMealPlan() {
        IRecipeRepository recipeRepository = new RecipeRepository();
        List<MealPlan> mealPlans = new ArrayList<>();
        List<String[]> fileContent = Tools.readCsvFile(path);

        for (int i = 1; i < fileContent.size(); i++) {
            String[] parts = fileContent.get(i);

            int mealPlanId = Integer.parseInt(parts[0].trim());
            LocalDate date = LocalDate.parse(parts[1].trim());
            int recipeId = Integer.parseInt(parts[2].trim());
            MealType mealType = MealType.valueOf(parts[3].trim().toUpperCase());

            Optional<Recipe> recipe = recipeRepository.findById(recipeId);
            if (recipe.isPresent() ){
                MealPlan mealPlan = new MealPlan(date, recipeId, mealType);
                mealPlan.setMealPlanId(mealPlanId);
                mealPlans.add(mealPlan);
            }else {
                throw new IllegalStateException(
                        "Recipe ID " + recipeId
                                + " not found for meal plan " + mealPlanId
                );
            }

        }
        return mealPlans;
    }

}
