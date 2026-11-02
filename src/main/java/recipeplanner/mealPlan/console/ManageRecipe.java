package recipeplanner.mealPlan.console;

import recipeplanner.mealPlan.exceptions.RecipeNotFoundException;
import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.model.Ingredient;
import recipeplanner.mealPlan.model.Recipe;
import recipeplanner.mealPlan.service.IRecipeService;
import recipeplanner.mealPlan.service.IingredientService;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class ManageRecipe {
    //dependencies
    private final IingredientService ingredientService;
    private final IRecipeService recipeService;
    private final Scanner scanner = new Scanner(System.in);

    public ManageRecipe(IingredientService ingredientService, IRecipeService recipeService) {
        this.ingredientService = ingredientService;
        this.recipeService = recipeService;
    }

    public void createRecipe() {
        Recipe recipe = buildAndSaveRecipe();
        // User cancelled recipe creation
        if (recipe == null) {
            System.out.println("Recipe creation cancelled.");
            return;
        }

        // Collect ingredients before saving
        addIngredientsToRecipe(recipe);
    }

    public void viewAllRecipes() {
        System.out.println("\n=== All Recipes ===");

        if (AppData.recipes.isEmpty()) {
            System.out.println("No recipes available. Add a recipe first.");
            return;
        }
        int index = 1;

        for (Recipe recipe : AppData.recipes) {
            System.out.println("\n" + index + ". " + recipe.getName());
            System.out.println("Ingredients:");
            for (Ingredient ingredient : getRecipeIngredient(recipe.getRecipeId())) {
                System.out.printf("   - %-15s %s %s%n",
                        ingredient.getName(),
                        ingredient.getQuantity(),
                        ingredient.getUnit());
            }
            index++;
        }

        System.out.println("\nTotal recipes: " + AppData.recipes.size());
    }

    public void editRecipe() {
        Recipe selectedRecipe ;

        System.out.println("\n=== Edit a Recipe ===");

        if (recipeService.findAll().isEmpty()) {
            System.out.println("No recipes available to edit.");
            return;
        }

        System.out.print("Enter recipe name (0 to cancel): ");
        String name = scanner.nextLine().trim();

        if (name.equals("0")) {
            return;
        }
        try {
            selectedRecipe =  recipeService.getRecipeByName(name);
        } catch (RecipeNotFoundException e) {
            System.out.println(e.getMessage());
            return;
        }

        int choice = 0;

        do {
            System.out.println("\n=== Edit Recipe Menu ===");
            System.out.println("1. Rename Recipe");
            System.out.println("2. Add Ingredient");
            System.out.println("3. Remove Ingredient");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    // Rename the recipe
                    renameRecipe(selectedRecipe);
                    break;
                case 2:
                    // Add an ingredient
                    addIngredientsToRecipe(selectedRecipe);
                    break;
                case 3:
                    // Remove an ingredient
                    ingredientService.removeIngredientsByRecipeId(selectedRecipe.getRecipeId());
                    break;
                case 0:
                    System.out.println("Returning to recipe menu.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    public void deleteRecipe() {
        System.out.println("\n=== Delete a Recipe ===");

        if (recipeService.findAll().isEmpty()) {
            System.out.println("No recipes available to delete.");
            return;
        }

        System.out.print("Enter recipe name to delete (0 to cancel): ");
        String name = scanner.nextLine().trim();

        if (name.equals("0")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        if (name.isEmpty()) {
            System.out.println("Recipe name cannot be empty.");
            return;
        }

        try {
            Recipe recipeToDelete = recipeService.getRecipeByName(name);

            System.out.printf(
                    "Are you sure you want to delete '%s'? (y/n): ",
                    recipeToDelete.getName()
            );

            String confirmation = scanner.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            recipeService.delete(recipeToDelete.getRecipeId());

            System.out.println("Recipe deleted successfully.");

        } catch (RecipeNotFoundException e) {
            System.out.println("Recipe not found: " + name);
        }
    }

    private List<Ingredient> getRecipeIngredient(int recipeId){
        return ingredientService.findIngredientByRecipeId(recipeId);
    }

    private void addIngredientsToRecipe(Recipe recipe) {
        String answer;

        while (true) {
            System.out.print("Do you want to add ingredients? (y/n): ");
            answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("y")
                    || answer.equalsIgnoreCase("n")) {
                break;
            }

            System.out.println("Please enter 'y' or 'n'.");
        }

        if (answer.equalsIgnoreCase("n")) {
            return;
        }

        while (true) {
            Ingredient ingredient = buildIngredient(recipe);

            if (ingredient == null) {
                break;
            }
            ingredientService.save(ingredient);
            // recipe.getIngredients().add(ingredient);
            System.out.println("Ingredient added successfully.");

            while (true) {
                System.out.print("Add another ingredient? (y/n): ");
                answer = scanner.nextLine().trim();

                if (answer.equalsIgnoreCase("y")
                        || answer.equalsIgnoreCase("n")) {
                    break;
                }

                System.out.println("Please enter 'y' or 'n'.");
            }

            if (answer.equalsIgnoreCase("n")) {
                break;
            }
        }
    }

    private Ingredient buildIngredient(Recipe recipe) {
        String name;

        while (true) {
            System.out.print("Enter ingredient name (0 to finish): ");
            name = scanner.nextLine().trim();

            if (name.equals("0")) {
                return null;
            }

            if (!name.isEmpty()) {
                break;
            }

            System.out.println("Ingredient name cannot be empty.");
        }

        double quantity;

        while (true) {
            System.out.print("Enter quantity: ");

            try {
                quantity = Double.parseDouble(scanner.nextLine().trim());

                if (Double.isFinite(quantity) && quantity > 0) {
                    break;
                }

                System.out.println("Quantity must be a positive number.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        String unit;

        while (true) {
            System.out.print("Enter unit (g, ml, pieces, etc.): ");
            unit = scanner.nextLine().trim();

            if (!unit.isEmpty()) {
                break;
            }

            System.out.println("Unit cannot be empty.");
        }

        return new Ingredient(recipe.getRecipeId(), name, quantity, unit);
    }

    private Recipe buildAndSaveRecipe() {

        System.out.println("\n=== Add a Recipe ===");

        String name;

        while (true) {
            System.out.print("Enter recipe name (0 to cancel): ");
            name = scanner.nextLine().trim();

            if (name.equals("0")) {
                return null;
            }

            if (!name.isEmpty()) {
                break;
            }

            System.out.println("Recipe name cannot be empty.");
        }

        int service;

        while (true) {
            System.out.print("Enter number of servings: ");

            if (scanner.hasNextInt()) {
                service = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                if (service > 0) {
                    break;
                }

                System.out.println("Servings must be greater than zero.");
            } else {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Consume invalid input
            }
        }

        System.out.print("Enter description: ");
        String description = scanner.nextLine().trim();
        recipeService.createRecipe(name, description, service);

        return new Recipe(name, service, description);
    }

    private void renameRecipe(Recipe recipe) {
        System.out.print("Enter new recipe name (0 to cancel): ");
        String newName = scanner.nextLine().trim();

        if (newName.equals("0")) {
            System.out.println("Rename cancelled.");
            return;
        }

        if (newName.isEmpty()) {
            System.out.println("Recipe name cannot be empty.");
            return;
        }

        // Allow the recipe to keep its current name
        if (recipe.getName().equalsIgnoreCase(newName)) {
            System.out.println("The recipe already has this name.");
            return;
        }

        // Check whether another recipe already uses the name

            Recipe existingRecipe = recipeService.getRecipeByName(newName);

            if (existingRecipe != null) {
                System.out.println("A recipe with this name already exists.");
                return;
            }

        recipe.setName(newName);
        recipeService.update(recipe);

        System.out.println("Recipe renamed successfully.");
    }

}
