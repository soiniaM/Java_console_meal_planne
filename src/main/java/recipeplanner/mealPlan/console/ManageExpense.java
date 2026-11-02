package recipeplanner.mealPlan.console;

import org.fusesource.jansi.Ansi;
import recipeplanner.mealPlan.model.GroceryExpense;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.ShoppingListItem;
import recipeplanner.mealPlan.repository.GroceryExpenseRepository;
import recipeplanner.mealPlan.repository.MealPlanRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.service.*;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.fusesource.jansi.Ansi.ansi;

public class ManageExpense {

  //  private ManageExpenseConsole manageExpenseConsole = new ManageExpenseConsole();
    private final IMealPlanService mealPlanService = new MealPanService();
    private final ShoppingListService shoppingListService = new ShoppingListService();
    private final IExpenseService expenseService = new ExpenseService();
    private final Scanner scanner = new Scanner(System.in);

    public void recordExpenses() {

        System.out.println(ansi().fg(Ansi.Color.CYAN).bold()
                .a("\n=== Track Grocery Expenses ===")
                .reset());
        LocalDate startDate = readDate("Enter start date (yyyy-MM-dd): ");
        LocalDate endDate = readDate("Enter end date (yyyy-MM-dd): ");
        if (endDate.isBefore(startDate)) {
            System.out.println(ansi().fg(Ansi.Color.RED)
                    .a("End date cannot be before start date.")
                    .reset());
            return;
        }

        List<MealPlan> meals = mealPlanService.findByDatesInterval(startDate, endDate);

        if (meals.isEmpty()) {
            return;
        }

        List<ShoppingListItem> shoppingList =
                shoppingListService.calculateShoppingList(meals);

        if (shoppingList.isEmpty()) {
            System.out.println("No ingredients found for these meals.");
            return ;
        }

    List<GroceryExpense> purchases = collectPurchases(shoppingList);

        if (purchases.isEmpty()) {
            System.out.println("No purchases to record.");
            return;
        }

        displayPurchaseSummary(purchases);

        if (confirm("Save these expenses? (y/n): ")) {
            expenseService.saveAll(purchases);

            System.out.println(ansi().fg(Ansi.Color.GREEN)
                    .a("Expenses saved successfully.")
                    .reset());
        } else {
            System.out.println(ansi().fg(Ansi.Color.YELLOW)
                    .a("Expense saving cancelled.")
                    .reset());
        }

    }

    public void displayExpenditureHistory(){
        List<GroceryExpense> expenses = expenseService.findAll();

        if (expenses.isEmpty()) {
            ConsoleUI.printInfo("No expenditure history available.");
            return;
        }
        Map<LocalDate, BigDecimal> weeklyExpenses = expenseService.calculateWeeklyExpenses(expenses);
        displayWeeklyExpenses(weeklyExpenses);

        BigDecimal average =
                expenseService.calculateAverageWeeklyExpense(weeklyExpenses);

        displayAverage(average);
    }

    private void displayAverage(BigDecimal average) {
        System.out.println("--------------------------------");

        System.out.printf("%-20s $%.2f%n", "Average:", average);
    }

    private void displayWeeklyExpenses(
            Map<LocalDate, BigDecimal> weeklyExpenses) {

        System.out.println(ansi().fg(Ansi.Color.CYAN).bold()
                .a("\n       EXPENDITURE HISTORY")
                .reset());

        System.out.printf("%-20s %s%n", "Week", "Total");
        System.out.println("--------------------------------");

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM dd");

        weeklyExpenses.forEach((week, total) ->
                System.out.printf("%-20s $%.2f%n",
                        week.format(formatter),
                        total)
        );
    }

    private void displayPurchaseSummary(List<GroceryExpense> purchases) {
        System.out.println(ansi().fg(Ansi.Color.CYAN).bold()
                .a("\n=== Purchase Summary ===")
                .reset());

        for (GroceryExpense purchase : purchases) {
            System.out.printf("%-20s %8.2f %-5s $%s  %s%n",
                    purchase.getIngredientName(),
                    purchase.getQuantity(),
                    purchase.getUnit(),
                    purchase.getPrice(),
                    purchase.getPurchaseDate());
        }

        BigDecimal total = expenseService.calculateTotal(purchases);

        System.out.println(ansi().fg(Ansi.Color.GREEN).bold()
                .a("Total: $" + total)
                .reset());
    }

    private LocalDate readDate(String message) {
        while (true) {
            ConsoleUI.printPrompt(message);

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

    private List<GroceryExpense> collectPurchases(
            List<ShoppingListItem> shoppingList) {

        List<GroceryExpense> purchases = new ArrayList<>();

        System.out.println(ansi().fg(Ansi.Color.CYAN).bold()
                .a("\n=== Record Grocery Purchases ===")
                .reset());

        for (ShoppingListItem item : shoppingList) {

            System.out.println(ansi().fg(Ansi.Color.YELLOW).bold()
                    .a("\nIngredient: ")
                    .reset()
                    .a(item.getName()));

            System.out.printf("Required quantity: %.2f %s%n",
                    item.getRequiredQuantity(),
                    item.getUnit());

            if (!confirm("Did you purchase this ingredient? (y/n): ")) {
                System.out.println(ansi().fg(Ansi.Color.RED)
                        .a("Skipped.")
                        .reset());
                continue;
            }

            LocalDate purchaseDate = readPurchaseDate();
            double quantity = readPositiveQuantity();
            String unit = readUnit();
            BigDecimal price = readPrice();

            GroceryExpense expense = new GroceryExpense(
                    price,
                    unit,
                    quantity,
                    item.getName(),
                    purchaseDate
            );

            purchases.add(expense);

            System.out.println(ansi().fg(Ansi.Color.GREEN)
                    .a("Purchase added to pending list.")
                    .reset());
        }

        return purchases;
    }

    private boolean confirm(String message) {
        while (true) {
            System.out.print(ansi().fg(Ansi.Color.CYAN).a(message).reset());

            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println(ansi().fg(Ansi.Color.RED)
                    .a("Please enter y or n.")
                    .reset());
        }
    }

    private double readPositiveQuantity() {
        while (true) {
            System.out.print("Actual quantity purchased: ");
            try {
                double quantity = Double.parseDouble(scanner.nextLine().trim());

                if (Double.isFinite(quantity) && quantity > 0) {
                    return quantity;
                }
            } catch (NumberFormatException ignored) {
                // Show the validation message below.
            }

            System.out.println("Enter a valid quantity greater than zero.");
        }
    }

    private String readUnit() {
        while (true) {
            System.out.print("Unit (e.g. g, kg, pcs): ");
            String unit = scanner.nextLine().trim();

            if (!unit.isBlank()) {
                return unit;
            }

            System.out.println("Unit cannot be empty.");
        }
    }

    private BigDecimal readPrice() {
        while (true) {
            System.out.print("Total price paid: ");
            try {
                BigDecimal price = new BigDecimal(scanner.nextLine().trim());

                if (price.scale() <= 2 && price.signum() >= 0) {
                    return price;
                }
            } catch (NumberFormatException ignored) {
                // Show the validation message below.
            }

            System.out.println(
                    "Enter a non-negative price with at most two decimal places."
            );
        }
    }

    private LocalDate readPurchaseDate() {
        return readDate("Purchase date (yyyy-MM-dd): ");
    }
}