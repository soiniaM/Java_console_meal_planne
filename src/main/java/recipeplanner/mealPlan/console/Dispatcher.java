package recipeplanner.mealPlan.console;

public class Dispatcher {

    private final RecipeDispatcher recipeDispatcher;
    private final MealPlanDispatcher mealPlanDispatcher;
    private final ShoppingListSDispatcher shoppingListSDispatcher;
    private final AiMealPlanDispatcher aiMealPlanDispatcher;
    private final ExpenseDispatcher expenseDispatcher;

    public Dispatcher(RecipeDispatcher recipeDispatcher,
                      MealPlanDispatcher mealPlanDispatcher,
                      ShoppingListSDispatcher manageShoppingListConsole,
                      AiMealPlanDispatcher aiManageMealPlanConsole,
                      ExpenseDispatcher manageExpenseConsole) {
        this.recipeDispatcher = recipeDispatcher;
        this.mealPlanDispatcher = mealPlanDispatcher;
        this.shoppingListSDispatcher = manageShoppingListConsole;
        this.aiMealPlanDispatcher = aiManageMealPlanConsole;
        this.expenseDispatcher = manageExpenseConsole;
    }

    public  void dispatch(int choiceNumber){
        switch (choiceNumber) {

            case 1:
                recipeDispatcher.manageRecipes();
                break;

            case 2:
                mealPlanDispatcher.manageMealPlans();
                break;

            case 3:
                 shoppingListSDispatcher.viewShoppingListByDateInterval();
                break;

            case 4:
                expenseDispatcher.manageExpense();
                break;

            case 5:
               aiMealPlanDispatcher.generateMealPlan();
                break;
            case 6:
                System.out.println("View Weekly Summary is not yet implemented.");

            case 0:
                System.out.println("Thank you for using Meal Planner!");
                break;

            default:
                System.out.println("Invalid option. Please try again.");
        }
    }
}
