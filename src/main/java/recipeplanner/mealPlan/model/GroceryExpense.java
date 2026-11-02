package recipeplanner.mealPlan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GroceryExpense {
    private  static int nextId = 1;
    private int expenseId;
    private LocalDate purchaseDate;
    private String ingredientName;
    private double quantity;
    private String unit;
    private BigDecimal price;

    public GroceryExpense() {
    }

    public GroceryExpense(BigDecimal price, String unit, double quantity, String ingredientName, LocalDate purchaseDate) {
        this.expenseId = nextId++;
        this.price = price;
        this.unit = unit;
        this.quantity = quantity;
        this.ingredientName = ingredientName;
        this.purchaseDate = purchaseDate;
    }

    public GroceryExpense(int expenseId,
                          BigDecimal price, String unit,
                          double quantity, String ingredientName, LocalDate purchaseDate) {
        this.expenseId = expenseId;
        this.price = price;
        this.unit = unit;
        this.quantity = quantity;
        this.ingredientName = ingredientName;
        this.purchaseDate = purchaseDate;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "GroceryExpense{" +
                "expenseId=" + expenseId +
                ", purchaseDate=" + purchaseDate +
                ", ingredientId=" + ingredientName +
                ", quantity=" + quantity +
                ", unit='" + unit + '\'' +
                ", price=" + price +
                '}';
    }
}