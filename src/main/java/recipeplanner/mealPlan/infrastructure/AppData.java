package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.Recipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppData {
    //this collection will load once we run the  project and will be used all over the project
    public static Set<Recipe> recipes = new HashSet<>();
    public static List<Ingredient> ingredients = new ArrayList<>();
    public static List<MealPlan> mealPlans = new ArrayList<>();

   private final MealPlanCsvReader mealPlanCsvReader =new MealPlanCsvReader();
    private final RecipeCsvReader recipeCsvReader =new RecipeCsvReader();
    private final IngredientCsvReader ingredientCsvReader =new IngredientCsvReader();


    public  void loadAllDataFromFile() {
        recipes = recipeCsvReader.loadRecipes();
        ingredients = ingredientCsvReader.loadIngredients();
        mealPlans = mealPlanCsvReader.loadMealPlan();
    }


}
