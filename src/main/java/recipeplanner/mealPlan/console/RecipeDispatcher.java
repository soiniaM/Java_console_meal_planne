package recipeplanner.mealPlan.console;

import org.fusesource.jansi.Ansi;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.util.Scanner;

public class ManageRecipeConsole {

    private final ManageRecipe manageRecipe;
    private final Scanner scanner;

    public ManageRecipeConsole(ManageRecipe manageRecipe, Scanner scanner) {
        this.manageRecipe = manageRecipe;
        this.scanner = scanner;
    }

    public void manageRecipes() {
        boolean running = true;

        while (running) {
            ConsoleUI.printHeader("MANAGE RECIPES");

            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.GREEN)
                    .a("  1. Add Recipe")
                    .reset());

            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.GREEN)
                    .a("  2. View Recipes")
                    .reset());

            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.GREEN)
                    .a("  3. Edit Recipe")
                    .reset());

            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.GREEN)
                    .a("  4. Delete Recipe")
                    .reset());

            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.RED)
                    .a("  0. Back to Main Menu")
                    .reset());
            System.out.print(Ansi.ansi()
                    .fg(Ansi.Color.YELLOW)
                    .bold()
                    .a("\nChoose an option: ")
                    .reset());

            if (!scanner.hasNextInt()) {
                System.out.println(Ansi.ansi()
                        .fg(Ansi.Color.RED)
                        .a("Invalid input. Please enter a number.")
                        .reset());

                scanner.nextLine();
                continue;
            }

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    manageRecipe.createRecipe();
                    break;
                case 2:
                    manageRecipe.viewAllRecipes();
                    break;
                case 3:
                    manageRecipe.editRecipe();
                    break;
                case 4:
                    manageRecipe.deleteRecipe();
                    break;
                case 0:
                    running = false;
                    System.out.println(Ansi.ansi()
                            .fg(Ansi.Color.CYAN)
                            .a("\nReturning to Main Menu...")
                            .reset());
                    break;
                default:
                    System.out.println(Ansi.ansi()
                            .fg(Ansi.Color.RED)
                            .a("Invalid option. Please try again.")
                            .reset());
            }
        }
    }
}