package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MealPlanCsvManager {
    IRecipeRepository recipeRepository = RecipeRepository.getInstance();

    private final URL resource;
    private final Path path;

    public MealPlanCsvManager() {
        this.resource = Objects.requireNonNull(
                getClass()
                        .getClassLoader()
                        .getResource("data/mealPlans.csv"),
                "mealPlans.csv not found in resources/data"
        );

        try {
            this.path = Paths.get(resource.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(
                    "Unable to resolve recipes.csv path", e
            );
        }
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
/*
    public static class ShoppingListManager {


        public static void generateShoppingList(List<MealPlan> meals) {
            // Get the recipe IDs from the planned meals
            Set<Integer> recipeIds = meals.stream()
                    .map(MealPlan::getRecipeId)
                    .collect(Collectors.toSet());

            Map<String, Double> quantities = AppData.ingredients.stream()
                    // Keep ingredients belonging to planned recipes
                    .filter(ingredient ->
                            recipeIds.contains(ingredient.getRecipeId()))
                    // Group by ingredient name and unit
                    .collect(Collectors.groupingBy(
                            ingredient ->
                                    ingredient.getName().trim().toLowerCase()
                                            + "|" + ingredient.getUnit()
                                            .trim().toLowerCase(),
                            // Sum quantities for matching ingredients and units
                            Collectors.summingDouble(
                                    Ingredient::getQuantity)
                    ));

            displayShoppingList(quantities);
        }

        private static void displayShoppingList(Map<String, Double> quantities) {
            ConsoleUI.printHeader("SHOPPING LIST");

            if (quantities.isEmpty()) {
                ConsoleUI.printInfo("Your shopping list is empty.");
                return;
            }

            System.out.printf("%-25s %-15s %-15s%n",
                    "INGREDIENT", "QUANTITY", "UNIT");

            System.out.println("-".repeat(55));

            quantities.forEach((key, quantity) -> {
                String[] parts = key.split("\\|", 2);

                String ingredient = parts[0];
                String unit = parts.length > 1 ? parts[1] : "";

                System.out.printf("%-25s %-15.2f %-15s%n",
                        ingredient, quantity, unit);
            });

            System.out.println("-".repeat(55));
        }
    }
*/
}