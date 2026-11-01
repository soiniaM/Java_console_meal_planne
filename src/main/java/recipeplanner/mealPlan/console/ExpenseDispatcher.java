package recipeplanner.mealPlan.console;

import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.util.Scanner;

import static org.fusesource.jansi.Ansi.ansi;

public class ManageExpenseConsole {
    ;
    private final Scanner scanner = new Scanner(System.in);
    ManageExpense manageExpense = new ManageExpense();

    public void manageExpense() {
        boolean running = true;
        while (running) {
            ConsoleUI.printHeader("MANAGE Groceries Expenses");

            System.out.println();
            ConsoleUI.printMenuOption(1, "RECORD EXPENSES");
            ConsoleUI.printMenuOption(2, "EXPENDITURE HISTORY");
            System.out.println();
            System.out.println(
                    ansi().fgBrightBlack()
                            .a("  00  ›  Back to Main Menu")
                            .reset()
            );
            System.out.println();
            ConsoleUI.printPrompt("  Choose an option: ");

            String input = scanner.nextLine().trim();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Please enter a valid number.");
                continue;
            }
            switch (choice) {
                case 1 -> manageExpense.recordExpenses();

                case 2 -> manageExpense.displayExpenditureHistory();

                case 0 -> running = false;

                default -> ConsoleUI.printError("Invalid option. Please try again.");
            }
        }
    }
}