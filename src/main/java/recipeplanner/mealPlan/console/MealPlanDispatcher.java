package recipeplanner.mealPlan.console;

import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.util.Scanner;

import static org.fusesource.jansi.Ansi.ansi;

public class ManageMealPlanConsole {

    private final Scanner scanner = new Scanner(System.in);
    private final ManageMealPlan manageMealPlan;

    public ManageMealPlanConsole(ManageMealPlan manageMealPlan) {
        this.manageMealPlan = manageMealPlan;
    }

    public void manageMealPlans() {

        while (true) {
            ConsoleUI.printHeader("MANAGE MEAL PLANS");

            System.out.println();
            ConsoleUI.printMenuOption(1, "Create a Weekly Meal Plan");
            ConsoleUI.printMenuOption(2, "View Weekly Meal Plans");
            ConsoleUI.printMenuOption(3, "Edit a Weekly Meal Plan");
            ConsoleUI.printMenuOption(4, "Delete a Weekly Meal Plan");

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
                case 1 -> manageMealPlan.createWeeklyMealPlan();

                case 2 -> manageMealPlan.viewWeeklyMealPlans();

                case 3 -> ConsoleUI.printInfo(
                        "Edit Weekly Meal Plan is not implemented yet.");

                case 4 -> ConsoleUI.printInfo(
                        "Delete Weekly Meal Plan is not implemented yet.");

                case 0 -> {
                    ConsoleUI.printInfo("Returning to the main menu...");
                    return;
                }

                default -> ConsoleUI.printError(
                        "Invalid choice. Select an option from 0 to 4.");
            }

            System.out.println();
            ConsoleUI.printPrompt("Press Enter to continue...");
            scanner.nextLine();
        }
    }

}