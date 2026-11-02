package recipeplanner.mealPlan.console;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.service.ShoppingListService;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ShoppingListSDispatcher {

    private final Scanner scanner = new Scanner(System.in);
    private final ShoppingListService shoppingListService = new ShoppingListService();

    public void viewShoppingListByDateInterval() {

        ConsoleUI.printHeader("GENERATE SHOPPING LIST");
        // Collect start date
        LocalDate startDate = readDate("Enter start date (yyyy-MM-dd, 0 to cancel): ");
        if (startDate == null) {
            ConsoleUI.printInfo("Operation cancelled.");
            return;
        }
        // Collect end date
        LocalDate endDate = readDate("Enter end date (yyyy-MM-dd, 0 to cancel): ");
        if (endDate == null) {
            ConsoleUI.printInfo("Operation cancelled.");
            return;
        }
        // Validate date range
        if (endDate.isBefore(startDate)) {
            ConsoleUI.printError(
                    "End date cannot be before start date."
            );
            return;
        }
        // Retrieve matching meal plans
        List<MealPlan> matchingMeals = getMealPlanByDates(startDate, endDate);

        if (matchingMeals.isEmpty()) {
            ConsoleUI.printInfo(
                    "No meal plans found for the selected period."
            );
            return;
        }

        ConsoleUI.printSuccess(
                "Generating shopping list..."
        );
        shoppingListService.generateShoppingList(matchingMeals);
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

    private List<MealPlan> getMealPlanByDates(
            LocalDate startDate,
            LocalDate endDate) {

        List<MealPlan> matchingMeals = AppData.mealPlans.stream()
                .filter(meal -> !meal.getDate().isBefore(startDate)
                        && !meal.getDate().isAfter(endDate))
                .sorted(Comparator.comparing(MealPlan::getDate)
                        .thenComparing(MealPlan::getMealType))
                .toList();

        if (matchingMeals.isEmpty()) {
            ConsoleUI.printInfo(
                    "No meals planned for this date interval."
            );
        }

        return matchingMeals;
    }

}