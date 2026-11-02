package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.MealPlan;
import recipeplanner.mealPlan.model.ShoppingListItem;
import recipeplanner.mealPlan.repository.IingredientRepository;
import recipeplanner.mealPlan.repository.IngredientRepository;
import recipeplanner.mealPlan.ui_helper.ConsoleUI;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ShoppingListService {
    public IingredientRepository ingredientRepository = IngredientRepository.getInstance();

    public  void generateShoppingList(List<MealPlan> meals) {

        Map<String, Double> quantities = getIngredientFromMealPlan(meals);
        displayShoppingList(quantities);
    }

    public List<ShoppingListItem> calculateShoppingList(List<MealPlan> meals) {

        Set<Integer> recipeIds = meals.stream()
                .map(MealPlan::getRecipeId)
                .collect(Collectors.toSet());

        Map<String, List<Ingredient>> groupedIngredients =
                ingredientRepository.findAll().stream()
                        .filter(ingredient ->
                                recipeIds.contains(ingredient.getRecipeId()))
                        .collect(Collectors.groupingBy(
                                ingredient ->
                                        ingredient.getName().trim().toLowerCase()
                                                + "|"
                                                + ingredient.getUnit()
                                                .trim().toLowerCase()
                        ));

        return groupedIngredients.values().stream()
                .map(group -> {
                    Ingredient first = group.get(0); // used to collect common info(name,unit,id)

                    double totalQuantity = group.stream()
                            .mapToDouble(Ingredient::getQuantity)
                            .sum();

                    return new ShoppingListItem(
                            first.getIngredientId(),
                            first.getName(),
                            first.getUnit(),
                            totalQuantity
                    );
                })
                .toList();
    }

    private  Map<String, Double> getIngredientFromMealPlan(List<MealPlan> meals){

        // Get the recipe IDs from the planned meals
        Set<Integer> recipeIds = meals.stream()
                .map(MealPlan::getRecipeId)
                .collect(Collectors.toSet());
    return   ingredientRepository.findAll().stream()
                // Keep ingredients belonging to planned recipes
                .filter(ingredient ->
                        recipeIds.contains(ingredient.getRecipeId()))
                // Group by ingredient name and unit
                .collect(Collectors.groupingBy(
                        ingredient ->
                                ingredient.getName().trim().toLowerCase()
                                        + "|" + ingredient.getUnit()
                                        .trim().toLowerCase(),
                        // Sum quantities for matching ingredients and units
                        Collectors.summingDouble(
                                Ingredient::getQuantity)
                ));
    }

    private static void displayShoppingList(Map<String, Double> quantities) {
        ConsoleUI.printHeader("SHOPPING LIST");

        if (quantities.isEmpty()) {
            ConsoleUI.printInfo("Your shopping list is empty.");
            return;
        }

        System.out.printf("%-25s %-15s %-15s%n",
                "INGREDIENT", "QUANTITY", "UNIT");

        System.out.println("-".repeat(55));

        quantities.forEach((key, quantity) -> {
            String[] parts = key.split("\\|", 2);

            String ingredient = parts[0];
            String unit = parts.length > 1 ? parts[1] : "";

            System.out.printf("%-25s %-15.2f %-15s%n",
                    ingredient, quantity, unit);
        });

        System.out.println("-".repeat(55));
    }

}
