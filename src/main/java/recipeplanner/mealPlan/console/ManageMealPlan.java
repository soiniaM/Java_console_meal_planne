package recipeplanner.mealPlan.console;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.MealType;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IMealPlanRepository;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.service.*;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ManageMealPlan {

    private final ManageRecipe manageRecipe;
    private final IRecipeService recipeService = new RecipeService();
    private final IMealPlanService mealPlanService = new MealPanService();
    private final Scanner scanner = new Scanner(System.in);

    public ManageMealPlan(ManageRecipe manageRecipe) {
        this.manageRecipe = manageRecipe;
    }

    public void createWeeklyMealPlan() {

        ConsoleUI.printHeader("CREATE WEEKLY MEAL PLAN");

        if (AppData.recipes.isEmpty()) {
            ConsoleUI.printError(
                    "No recipes available. Please add a recipe first.");
            return;
        }

        LocalDate date = getMealDate();

        if (date == null) {
            ConsoleUI.printInfo("Meal planning cancelled.");
            return;
        }

        MealType mealType = getMealType();

        if (mealType == null) {
            ConsoleUI.printInfo("Meal planning cancelled.");
            return;
        }

        boolean alreadyPlanned = AppData.mealPlans.stream()
                .anyMatch(entry ->
                        entry.getDate().equals(date)
                                && entry.getMealType() == mealType);

        if (alreadyPlanned) {
            ConsoleUI.printError(
                    "A recipe is already planned for this meal.");
            return;
        }

        Recipe selectedRecipe = selectOrCreateRecipe();

        if (selectedRecipe == null) {
            ConsoleUI.printInfo("Meal planning cancelled.");
            return;
        }

        mealPlanService.save(date, selectedRecipe.getRecipeId(), mealType);

        ConsoleUI.printSuccess("Meal planned successfully!");

        System.out.println();
        System.out.println("  Date   : " + date);
        System.out.println("  Meal   : " + mealType);
        System.out.println("  Recipe : " + selectedRecipe.getName());
    }

    public void viewWeeklyMealPlans() {
        ShoppingListService shoppingListService = new ShoppingListService();
        ConsoleUI.printHeader("VIEW WEEKLY MEAL PLANS");

        // Collect the date range.
        LocalDate startDate = readDate("Enter start date (yyyy-MM-dd, 0 to cancel): ");
        List<MealPlan> matchingMeals = new ArrayList<>();
        if (startDate == null) {
            ConsoleUI.printInfo("Operation cancelled.");
        }

        LocalDate endDate = readDate("Enter end date (yyyy-MM-dd, 0 to cancel): ");

        if (endDate == null) {
            ConsoleUI.printInfo("Operation cancelled.");
        }

        // Validate the date range.
        if (endDate.isBefore(startDate)) {
            ConsoleUI.printError("End date cannot be before start date.");
        }
        matchingMeals = getMealPlanByDates(startDate, endDate);

        // Retrieve and display matching meal plans.
        displayMealPlanTable(startDate, endDate, matchingMeals);

        // Offer to generate a shopping list.
        ConsoleUI.printPrompt(
                "Would you like to generate a shopping list? (yes/no): "
        );

        String answer = scanner.nextLine().trim();

        if (answer.equalsIgnoreCase("yes")
                || answer.equalsIgnoreCase("y")) {

            if (matchingMeals.isEmpty()) {
                ConsoleUI.printInfo(
                        "No planned meals found for this date range."
                );
                return;
            }
            shoppingListService.generateShoppingList(matchingMeals);
        } else {
            ConsoleUI.printInfo("Shopping list generation skipped.");
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            ConsoleUI.printPrompt(prompt);

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                ConsoleUI.printInfo("Date selection cancelled.");
                return null;
            }

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                ConsoleUI.printError(
                        "Invalid date. Use yyyy-MM-dd or enter 0 to cancel."
                );
            }
        }
    }

    private LocalDate getMealDate() {

        while (true) {
            ConsoleUI.printPrompt(
                    "Enter meal date (YYYY-MM-DD, 0 to cancel): ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                ConsoleUI.printError(
                        "Invalid date. Please use YYYY-MM-DD.");
            }
        }
    }

    public List<MealPlan> getMealPlanByDates(
            LocalDate startDate,
            LocalDate endDate) {
        return mealPlanService.findByDatesInterval(startDate, endDate);
    }

    private MealType getMealType() {
        while (true) {
            System.out.println("\nSelect meal type:");
            System.out.println("1. Breakfast");
            System.out.println("2. Lunch");
            System.out.println("3. Dinner");
            System.out.print("Choose an option: ");

            //int mealChoice=0;

            try {
                int mealChoice = Integer.parseInt(scanner.nextLine().trim());
                switch (mealChoice) {
                    case 1:
                        return MealType.BREAKFAST;
                    case 2:
                        return MealType.LUNCH;
                    case 3:
                        return MealType.DINNER;
                    case 0:
                        return null;
                    default:
                        System.out.println("Invalid selection. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private Recipe selectOrCreateRecipe() {
        while (true) {
            ConsoleUI.printHeader("RECIPE SELECTION");

            ConsoleUI.printMenuOption(1, "Select an Existing Recipe");
            ConsoleUI.printMenuOption(2, "Add a New Recipe");
            ConsoleUI.printMenuOption(0, "Cancel");

            ConsoleUI.printPrompt("Choose an option: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1: {
                    Recipe recipe = chooseExistingRecipe();

                    if (recipe != null) {
                        return recipe;
                    }
                    break;
                }

                case 2:
                    manageRecipe.createRecipe();
                  //  ConsoleUI.printInfo("You can now select a recipe.");
                    break;

                case 0:
                    ConsoleUI.printInfo("Recipe selection cancelled.");
                    return null;

                default:
                    ConsoleUI.printError("Invalid choice. Please select 0, 1, or 2.");
            }
        }
    }

    private Recipe chooseExistingRecipe() {
        if (AppData.recipes.isEmpty()) {
            ConsoleUI.printError("No recipes available. Please add a recipe first.");
            return null;
        }

        List<Recipe> recipes = new ArrayList<>(AppData.recipes);

        while (true) {
            ConsoleUI.printHeader("AVAILABLE RECIPES");

            for (int i = 0; i < recipes.size(); i++) {
                ConsoleUI.printMenuOption(i + 1, recipes.get(i).getName());
            }

            ConsoleUI.printMenuOption(0, "Cancel");
            ConsoleUI.printPrompt("Select a recipe: ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid input. Please enter a number.");
                continue;
            }

            if (choice == 0) {
                ConsoleUI.printInfo("Recipe selection cancelled.");
                return null;
            }

            if (choice < 1 || choice > recipes.size()) {
                ConsoleUI.printError(
                        "Invalid selection. Choose a number between 1 and "
                                + recipes.size() + ", or 0 to cancel."
                );
                continue;
            }

            Recipe selectedRecipe = recipes.get(choice - 1);

            ConsoleUI.printSuccess(
                    "Selected recipe: " + selectedRecipe.getName()
            );

            return selectedRecipe;
        }
    }

    private void displayMealPlanTable(
            LocalDate startDate,
            LocalDate endDate,
            List<MealPlan> meals) {

        ConsoleUI.printHeader("WEEKLY MEAL PLAN");

        System.out.printf("  Period: %s to %s%n", startDate, endDate);
        System.out.println();

        System.out.printf(
                "%-15s %-25s %-25s %-25s%n",
                "DATE", "BREAKFAST", "LUNCH", "DINNER"
        );

        System.out.println("-".repeat(90));

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            String breakfast = "-";
            String lunch = "-";
            String dinner = "-";

            for (MealPlan meal : meals) {
                if (!meal.getDate().equals(date)) {
                    continue;
                }

                Optional<Recipe> recipe =
                        recipeService.findById(meal.getRecipeId());

                if (recipe.isEmpty()) {
                    continue;
                }

                String recipeName = recipe.get().getName();

                switch (meal.getMealType()) {
                    case BREAKFAST:
                        breakfast = recipeName;
                        break;

                    case LUNCH:
                        lunch = recipeName;
                        break;

                    case DINNER:
                        dinner = recipeName;
                        break;
                }
            }

            System.out.printf(
                    "%-15s %-25s %-25s %-25s%n",
                    date,
                    breakfast,
                    lunch,
                    dinner
            );
        }

        System.out.println("-".repeat(90));
    }

}
