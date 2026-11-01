package recipeplanner.mealPlan.console;

import org.fusesource.jansi.Ansi;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.repository.IRecipeRepository;
import recipeplanner.mealPlan.repository.RecipeRepository;
import recipeplanner.mealPlan.service.AIMealPlanService;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class AiManageMealPlanConsole {

    private final IRecipeRepository recipeRepository = RecipeRepository.getInstance();
    private final AIMealPlanService aiMealPlanService;

    public AiManageMealPlanConsole(AIMealPlanService aiMealPlanService) {
        this.aiMealPlanService = aiMealPlanService;
    }

    public void generateMealPlan() {

        Scanner scanner = new Scanner(System.in);
        try {

            // Header
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.CYAN)
                    .bold()
                    .a("\n=== AI MEAL PLAN GENERATOR ===")
                    .reset());
            // Start date
            System.out.print(Ansi.ansi()
                    .fg(Ansi.Color.YELLOW)
                    .a("\nEnter start date (yyyy-MM-dd): ")
                    .reset());

            LocalDate startDate =
                    LocalDate.parse(scanner.nextLine().trim());

            // End date
            System.out.print(Ansi.ansi()
                    .fg(Ansi.Color.YELLOW)
                    .a("Enter end date (yyyy-MM-dd): ")
                    .reset());
            LocalDate endDate =
                    LocalDate.parse(scanner.nextLine().trim());

            if (startDate.isAfter(endDate)) {
                System.out.println(Ansi.ansi()
                        .fg(Ansi.Color.RED)
                        .a("\nError: Start date must not be after end date.")
                        .reset());
                return;
            }
            // Generation message
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.CYAN)
                    .a("\nGenerating your meal plan with Ollama...")
                    .reset());
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.YELLOW)
                    .a("Please wait. This may take a little while.")
                    .reset());
            // Generate meal plan
            List<MealPlan> plans = aiMealPlanService.generateMealPlan(startDate, endDate);
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.GREEN)
                    .bold()
                    .a("\nYour meal plan was generated successfully!")
                    .reset());

            displayMealPlanTable(startDate, endDate, plans);

        } catch (DateTimeParseException e) {
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.RED)
                    .a("\nInvalid date. Please use yyyy-MM-dd.")
                    .reset());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.RED)
                    .a("\nAI generation was interrupted.")
                    .reset());

        } catch (IOException e) {
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.RED)
                    .a("\nCould not communicate with Ollama or parse its response: "
                            + e.getMessage())
                    .reset());

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(Ansi.ansi()
                    .fg(Ansi.Color.RED)
                    .a("\nCould not generate meal plan: " + e.getMessage())
                    .reset());
        }
    }

    private void displayMealPlanTable(
            LocalDate startDate,
            LocalDate endDate,
            List<MealPlan> meals) {

        ConsoleUI.printHeader("WEEKLY MEAL PLAN");

        System.out.println(Ansi.ansi()
                .fg(Ansi.Color.YELLOW)
                .a("Period: " + startDate + " to " + endDate)
                .reset());
        System.out.println();

        // Table header
        System.out.println(Ansi.ansi()
                .fg(Ansi.Color.CYAN)
                .bold()
                .a(String.format(
                        "%-15s %-25s %-25s %-25s",
                        "DATE", "BREAKFAST", "LUNCH", "DINNER"
                ))
                .reset());

        System.out.println(Ansi.ansi()
                .fg(Ansi.Color.WHITE)
                .a("-".repeat(90))
                .reset());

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
                        recipeRepository.findById(meal.getRecipeId());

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

            // Date
            System.out.print(Ansi.ansi()
                    .fg(Ansi.Color.YELLOW)
                    .a(String.format("%-15s", date))
                    .reset());

            // Breakfast
            System.out.print(formatMeal(breakfast, Ansi.Color.GREEN));

            // Lunch
            System.out.print(formatMeal(lunch, Ansi.Color.BLUE));

            // Dinner
            System.out.println(formatMeal(dinner, Ansi.Color.MAGENTA));
        }

        System.out.println(Ansi.ansi()
                .fg(Ansi.Color.WHITE)
                .a("-".repeat(90))
                .reset());
    }

    private String formatMeal(String meal, Ansi.Color color) {

        if ("-".equals(meal)) {
            return Ansi.ansi()
                    .fg(Ansi.Color.WHITE)
                    .a(String.format("%-25s", meal))
                    .reset()
                    .toString();
        }

        return Ansi.ansi()
                .fg(color)
                .a(String.format("%-25s", meal))
                .reset()
                .toString();
    }

}