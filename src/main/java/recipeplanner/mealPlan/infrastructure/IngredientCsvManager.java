package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Ingredient;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class IngredientCsvManager {

    private final URL resource;
    private final Path path;

    public IngredientCsvManager() {
        this.resource = Objects.requireNonNull(
                getClass()
                        .getClassLoader()
                        .getResource("data/ingredients.csv"),
                "recipes.csv not found in resources/data"
        );

        try {
            this.path = Paths.get(resource.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(
                    "Unable to resolve recipes.csv path", e
            );
        }
    }

    //private final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/ingredients.csv");
    public List<Ingredient> loadIngredients() {
        List<Ingredient>ingredients = new ArrayList<>();
        List<String[]> rows =
                Tools.readCsvFile(path);
        for (int i = 1; i < rows.size(); i++) {
            String[] parts = rows.get(i);

            int ingredientId = Integer.parseInt(parts[0].trim());
            int recipeId = Integer.parseInt(parts[1].trim());
            String name = parts[2].trim();
            double quantity = Double.parseDouble(parts[3].trim());
            String unit = parts[4].trim();

            Ingredient ingredient = new Ingredient(ingredientId,recipeId, name, quantity, unit);
            ingredient.setIngredientId(ingredientId);
            ingredients.add(ingredient);
        }
        return ingredients;
    }

    public  void writeIngredientInFile(Ingredient ingredient){
        if(Files.exists(path)){
            try (FileWriter writer = new FileWriter(
                    path.toFile(), true)) {
                writer.write(
                        ingredient.getIngredientId() + ","
                                + ingredient.getRecipeId() + ","
                                + ingredient.getName() + ","
                                + ingredient.getQuantity() + ","
                                + ingredient.getUnit()
                                + System.lineSeparator());
            } catch (IOException e) {
                throw new RuntimeException(
                        "Error saving ingredient to CSV", e);
            }
        }
    }

    public void removeIngredientsByRecipeId(int recipeId) {
        try {
            List<String> lines = Files.readAllLines(path);
            List<String> updatedLines = new ArrayList<>();

            if (!lines.isEmpty()) {
                updatedLines.add(lines.get(0)); // Keep header
            }

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");

                int currentRecipeId = Integer.parseInt(parts[1]);

                if (currentRecipeId != recipeId) {
                    updatedLines.add(lines.get(i));
                }
            }

            Files.write(path, updatedLines);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Error removing ingredients from CSV", e);
        }
    }

}