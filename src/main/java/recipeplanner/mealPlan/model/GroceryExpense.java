package recipeplanner.mealPlan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GroceryExpense {

    private int expenseId;
    private LocalDate purchaseDate;
    private String itemName;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal totalCost;
    private String store;

    public GroceryExpense() {
    }

    public GroceryExpense(int expenseId,
                          LocalDate purchaseDate,
                          String itemName,
                          BigDecimal quantity,
                          String unit,
                          BigDecimal totalCost,
                          String store) {

        this.expenseId = expenseId;
        this.purchaseDate = purchaseDate;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unit = unit;
        this.totalCost = totalCost;
        this.store = store;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public String getStore() {
        return store;
    }

    public void setStore(String store) {
        this.store = store;
    }
}