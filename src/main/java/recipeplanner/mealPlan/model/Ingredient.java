package recipeplanner.mealPlan.model;

public class Ingredient {
    private  static int nextId = 1;
    private int ingredientId;
    private int recipeId;
    private String name;
    private double quantity;
    private String unit;

    public Ingredient(int recipeId,String name, double quantity, String unit) {
        this.ingredientId= nextId++;
        this.recipeId = recipeId;
        this.name = name.trim();
        this.quantity = quantity;
        this.unit = unit.trim();
    }

    public Ingredient(int ingredientId, int recipeId,String unit, double quantity, String name) {
        this.ingredientId = ingredientId;
        this.unit = unit;
        this.quantity = quantity;
        this.name = name;
        this.recipeId = recipeId;
    }

    public Ingredient() {
    }

    public void setIngredientId(int ingredientId) {
        this.ingredientId = ingredientId;
    }

    public int getIngredientId() {
        return ingredientId;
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

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    @Override
    public String toString() {
        return "Ingredient{" +
                "name='" + name + '\'' +
                ", quantity=" + quantity +
                ", unit='" + unit + '\'' +
                '}';
    }


}

