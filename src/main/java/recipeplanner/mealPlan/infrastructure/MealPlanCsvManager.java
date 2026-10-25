package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MealPlanCsvManager {
    private final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/meal_plans.csv");
    IRecipeRepository recipeRepository = RecipeRepository.getInstance();


    private static MealPlanCsvManager instance;

    private MealPlanCsvManager() {
    }

    public static MealPlanCsvManager getInstance() {
        if (instance == null) {
            instance = new MealPlanCsvManager();
        }
        return instance;
    }

    public List<MealPlan> loadMealPlan() {
        List<MealPlan> mealPlans = new ArrayList<>();
        List<String[]> fileContent = Tools.readCsvFile(path);

        for (int i = 1; i < fileContent.size(); i++) {
            String[] parts = fileContent.get(i);

            int mealPlanId = Integer.parseInt(parts[0].trim());
            LocalDate date = LocalDate.parse(parts[1].trim());
            int recipeId = Integer.parseInt(parts[2].trim());
            MealType mealType = MealType.valueOf(parts[3].trim().toUpperCase());

            Optional<Recipe> recipe = recipeRepository.findById(recipeId);
            if (recipe.isPresent()) {
                MealPlan mealPlan = new MealPlan(date, recipeId, mealType);
                mealPlan.setMealPlanId(mealPlanId);
                mealPlans.add(mealPlan);
            } else {
                throw new IllegalStateException(
                        "Recipe ID " + recipeId
                                + " not found for meal plan " + mealPlanId
                );
            }

        }
        return mealPlans;
    }

    public void writeMealPlanInFile(MealPlan mealPlan) {
        if (Files.exists(path)) {
            try (FileWriter writer = new FileWriter(path.toFile(), true)) {

                writer.write(
                        mealPlan.getMealPlanId() + ","
                                + mealPlan.getDate() + ","
                                + mealPlan.getRecipeId() + ","
                                + mealPlan.getMealType()
                                + System.lineSeparator()
                );

            } catch (IOException e) {
                throw new RuntimeException("Error writing meal plan to CSV", e);
            }
        }
    }

    public void removeMealPlanFromFile(int mealPlanId) {
        List<String> lines = new ArrayList<>();

        try {
            // Read all lines from the CSV file
            lines = Files.readAllLines(path);

            // Keep the header and all records except the one to remove
            List<String> updatedLines = new ArrayList<>();

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);

                // Keep the CSV header
                if (i == 0) {
                    updatedLines.add(line);
                    continue;
                }

                String[] parts = line.split(",");

                int currentId = Integer.parseInt(parts[0]);

                if (currentId != mealPlanId) {
                    updatedLines.add(line);
                }
            }

            // Rewrite the file with the remaining records
            Files.write(path, updatedLines);

        } catch (IOException e) {
            throw new RuntimeException("Error removing meal plan from CSV", e);
        }
    }
}
