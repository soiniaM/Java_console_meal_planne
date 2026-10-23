package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class RecipeCsvReader {
    public final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/recipes.csv");

    public  Set<Recipe> loadRecipes(){

        Set<Recipe> recipes = new HashSet<>();
        List<String[]> rows = Tools.readCsvFile(path);

        // Skip the CSV header
        for (int i = 1; i < rows.size(); i++) {
            String[] parts = rows.get(i);

            int recipeId = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();

            String description = parts[2].trim();
            int service = Integer.parseInt(parts[3].trim());

            // Create the recipe
            Recipe recipe = new Recipe(name, service, description);
            recipe.setRecipeId(recipeId);
            recipes.add(recipe);
            System.out.println("recipe "+recipe);
        }
        return recipes;
    }



}
