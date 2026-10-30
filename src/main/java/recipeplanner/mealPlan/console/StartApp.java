package recipeplanner.mealPlan.ui.console;

import java.util.Scanner;

    public class StartApp {

        public static void getMainMenu() {
            Scanner scanner = new Scanner(System.in);
            Dispatcher dispatcher = new Dispatcher();

            int inputChoice;

            do {
                System.out.println("=================================");
                System.out.println("       MEAL PLANNER APP");
                System.out.println("=================================");
                System.out.println();
                System.out.println("Welcome to the Meal Planner!");
                System.out.println();
                System.out.println("1. Manage Recipes");
                System.out.println("2. Manage Weekly Meal Plans");
                System.out.println("3. View Shopping List");
                System.out.println("4. Track Grocery Expenses");
                System.out.println("5. AI Meal Planner");
                System.out.println("6. View Weekly Summary");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                while (!scanner.hasNextInt()) {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.next(); // Consume invalid input
                    System.out.print("Choose an option: ");
                }

                inputChoice = scanner.nextInt();
                scanner.nextLine(); // Consume the newline

                if (inputChoice >= 0 && inputChoice <= 6) {
                    dispatcher.dispatch(inputChoice);
                } else {
                    System.out.println("Invalid option. Please choose between 0 and 6.");
                }

            } while (inputChoice != 0);

            System.out.println("Thank you for using the Meal Planner!");
            // Do not close the Scanner here if other components still use System.in.
        }
    }