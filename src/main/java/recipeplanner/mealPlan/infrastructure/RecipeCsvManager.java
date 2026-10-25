package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Recipe;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class RecipeCsvManager {
    private final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/recipes.csv");
    private static  RecipeCsvManager instance;

    private  RecipeCsvManager() {}

    public static RecipeCsvManager getInstance() {
        if (instance==null){
            instance = new RecipeCsvManager();
        }
        return instance;
    }

    public  Set<Recipe> loadRecipesFromCsv(){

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

    public void writeRecipeInFile(Recipe recipe){
        if(Files.exists(path)){
            try (FileWriter writer = new FileWriter(
                    path.toFile(), true)) {

                writer.write(
                        recipe.getRecipeId() + ","
                                + recipe.getName() + ","
                                + recipe.getDescription() + ","
                                + recipe.getService()
                                + System.lineSeparator()
                );
            }
            catch (IOException e) {
                throw new RuntimeException("Error writing recipe to CSV", e);
            }
        }
    }

    public void removeRecipeFromFile(int recipeId) {
        try {
            List<String> lines = Files.readAllLines(path);
            List<String> updatedLines = new ArrayList<>();

            // Keep the CSV header
            updatedLines.add(lines.get(0));

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");

                int currentId = Integer.parseInt(parts[0]);

                if (currentId != recipeId) {
                    updatedLines.add(lines.get(i));
                }
            }

            // Rewrite the file without the deleted recipe
            Files.write(path, updatedLines);

        } catch (IOException e) {
            throw new RuntimeException("Error removing recipe from CSV", e);
        }
    }
}