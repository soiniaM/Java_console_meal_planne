
package recipeplanner.mealPlan.model;

public class ShoppingListItem {

    private final int ingredientId;
    private final String name;
    private final String unit;
    private final double requiredQuantity;

    public ShoppingListItem(
            int ingredientId,
            String name,
            String unit,
            double requiredQuantity) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.unit = unit;
        this.requiredQuantity = requiredQuantity;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public double getRequiredQuantity() {
        return requiredQuantity;
    }
}
