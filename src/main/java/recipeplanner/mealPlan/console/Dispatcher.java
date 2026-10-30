package recipeplanner.mealPlan.ui.console;

public class Dispatcher {

    public  void dispatch(int choiceNumber){
        switch (choiceNumber) {

            case 1:
                manageRecipeConsole.manageRecipes();
                // System.out.println("Recipe management selected.");
                break;

            case 2:
               // manageMealPlanConsole.manageWeeklyMealPlans();
                break;

            case 3:
               // manageShoppingListConsole.viewShoppingList();
                break;

            case 4:
                System.out.println("Expense tracking selected.");
                break;

            case 5:
               // aiManageMealPlanConsole.createAndDisplayAiMealPLan();
                break;


            case 0:
                System.out.println("Thank you for using Meal Planner!");
                break;

            default:
                System.out.println("Invalid option. Please try again.");
        }
    }
}
