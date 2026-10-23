package recipeplanner.mealPlan.model;

import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class Recipe {

    private  static int nextId = 1;
    private int recipeId;
    private String name;
    // private RecipeCategory category;
    private String description;
    private int service; //number of service
    private Set<Ingredient> ingredients = new HashSet<>();

    public Recipe(String name, int service,String desciption) {
        this.recipeId = nextId++;
        this.name = name;
        this.service=service;
        this.description=desciption;
    }

    public Recipe() {
    }

    public int getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getDescription() {
        return description;
    }

    public int getService() {
        return service;
    }

    public void setService(int service) {
        this.service = service;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Recipe other)) {
            return false;
        }

        return name.trim().equalsIgnoreCase(other.name.trim());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.trim().toLowerCase(Locale.ROOT));
    }

    public Set<Ingredient> getIngredients() {
        return ingredients;
    }

    public boolean addIngredient(Ingredient ingredient) {
        if ( !ingredients.add(ingredient)) {
            return false;
        }
        ingredients.add(ingredient);
        return true;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", service=" + service +
                ", ingredients=" + ingredients +
                '}';
    }
}
