package recipeplanner.mealPlan.console;

import org.fusesource.jansi.Ansi;
import recipeplanner.mealPlan.infrastructure.ai.AIMealPlanValidator;
import recipeplanner.mealPlan.infrastructure.ai.AIResponseParser;
import recipeplanner.mealPlan.infrastructure.ai.MealPlanPromptBuilder;
import recipeplanner.mealPlan.infrastructure.ai.OllamaClient;
import recipeplanner.mealPlan.service.*;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.util.Scanner;

public class StartApp {
    private final Scanner scanner = new Scanner(System.in);

    //dependencies
    private final IRecipeService recipeService = new RecipeService();
    private final IingredientService ingredientService = new IngredientService();

    private final ManageRecipe manageRecipe = new ManageRecipe(ingredientService, recipeService);
    private final RecipeDispatcher manageRecipeDispatcher = new RecipeDispatcher(manageRecipe);
    private final ManageMealPlan manageMealPlan = new ManageMealPlan(manageRecipe);
    private final MealPlanDispatcher mealPlanDispatcher = new MealPlanDispatcher(manageMealPlan);
    private final ShoppingListSDispatcher shoppingListSDispatcher = new ShoppingListSDispatcher();
    private final AiMealPlanDispatcher aiMealPlanDispatcher = new AiMealPlanDispatcher(getAiMealPlanService());
    private final ExpenseDispatcher expenseDispatcher = new ExpenseDispatcher();
/*

    private final IMealPlanRepository mealPlanRepository = MealPlanRepository.getInstance();
    private final IingredientRepository ingredientRepository = IngredientRepository.getInstance();
    private final IRecipeRepository recipeRepository = RecipeRepository.getInstance();

*/

    public void getMainMenu() {
        // Scanner scanner = new Scanner(System.in);

        Dispatcher dispatcher = new Dispatcher(
                manageRecipeDispatcher,
                mealPlanDispatcher,
                shoppingListSDispatcher,
                aiMealPlanDispatcher,
                expenseDispatcher
        );
        int inputChoice;

        do {
            ConsoleUI.printHeader("RECIPE & MEAL PLANNER");
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.CYAN)
                    .a("       Plan smarter. Eat better.")
                    .reset());

            System.out.println();

            ConsoleUI.printOption(1, "Manage Recipes");
            ConsoleUI.printOption(2, "Manage Weekly Meal Plans");
            ConsoleUI.printOption(3, "View Shopping List");
            ConsoleUI.printOption(4, "Track Grocery Expenses");
            ConsoleUI.printOption(5, "AI Meal Planner");
            ConsoleUI.printOption(6, "View Weekly Summary");
            ConsoleUI.printOption(0, "Exit");

            System.out.println();
            ConsoleUI.printPrompt("Choose an option: ");

            while (!scanner.hasNextInt()) {

                ConsoleUI.printError(
                        "Invalid input. Please enter a number."
                );
                scanner.next(); // Consume invalid input
                ConsoleUI.printPrompt("Choose an option: ");
            }

            inputChoice = scanner.nextInt();
            scanner.nextLine(); // Consume the newline

            if (inputChoice >= 0 && inputChoice <= 6) {
                dispatcher.dispatch(inputChoice);

            } else {
                ConsoleUI.printError(
                        "Invalid option. Please choose between 0 and 6."
                );
            }

        } while (inputChoice != 0);

        ConsoleUI.printSuccess(
                "\nThank you for using the Recipe & Meal Planner!"
        );
    }

    private AIMealPlanService getAiMealPlanService() {
        OllamaClient ollamaClient = new OllamaClient();
        MealPlanPromptBuilder mealPlanPromptBuilder = new MealPlanPromptBuilder();
        AIResponseParser aiResponseParser = new AIResponseParser();
        AIMealPlanValidator aiMealPlanValidator = new AIMealPlanValidator();
        IMealPlanService iMealPlanService = new MealPanService();
        return new AIMealPlanService(ollamaClient, mealPlanPromptBuilder,
                aiResponseParser, aiMealPlanValidator, iMealPlanService
        );

    }
}
