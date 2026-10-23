package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.Ingredient;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class IngredientCsvReader {

    public final Path path = Paths.get(Tools.HOME + "/Documents/DB-files/ingredients.csv");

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

            Ingredient ingredient = new Ingredient(recipeId, name, quantity, unit);
            ingredient.setIngredientId(ingredientId);
            ingredients.add(ingredient);
        }
        return ingredients;
    }


}
