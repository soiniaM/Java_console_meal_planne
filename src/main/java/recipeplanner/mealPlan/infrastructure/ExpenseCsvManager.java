package recipeplanner.mealPlan.infrastructure;

import recipeplanner.mealPlan.model.GroceryExpense;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExpenseCsvManager {

 private final URL resource;
    private final Path path;

    public ExpenseCsvManager() {
        this.resource = Objects.requireNonNull(
                getClass()
                        .getClassLoader()
                        .getResource("data/expenses.csv"),
                "expenses.csv not found in resources/data"
        );

        try {
            this.path = Paths.get(resource.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(
                    "Unable to resolve recipes.csv path", e
            );
        }
    }

    public List<GroceryExpense> loadExpensesFromCsv() {

        List<GroceryExpense> expenses = new ArrayList<>();
        List<String[]> rows = Tools.readCsvFile(path);

        // Skip the CSV header
        for (int i = 1; i < rows.size(); i++) {
            String[] parts = rows.get(i);

            int expenseId = Integer.parseInt(parts[0].trim());

            LocalDate purchaseDate =
                    LocalDate.parse(parts[1].trim());

            String ingredientName = parts[2].trim();

            // Quantity is optional
            double quantity = parts[3].trim().isEmpty()
                    ? null
                    : Double.parseDouble(parts[3].trim());

            // Unit is optional
            String unit = parts[4].trim().isEmpty()
                    ? null
                    : parts[4].trim();

            BigDecimal totalPrice =
                    new BigDecimal(parts[5].trim());

            GroceryExpense expense = new GroceryExpense(
                    expenseId,
                    totalPrice,
                    unit,
                    quantity,
                    ingredientName,
                    purchaseDate
            );

            expenses.add(expense);
        }

        return expenses;
    }

    public void writeExpenseInFile(GroceryExpense expense) {

        if (Files.exists(path)) {
            try (FileWriter writer = new FileWriter(
                    path.toFile(), true)) {

                writer.write(
                        expense.getExpenseId() + ","
                                + expense.getPurchaseDate()
                                + expense.getIngredientName() + ","
                                + expense.getQuantity() + ","
                                + expense.getUnit() + ","
                                + expense.getPrice() + ","
                                + System.lineSeparator()
                );

            } catch (IOException e) {
                throw new RuntimeException(
                        "Error writing expense to CSV", e);
            }
        }
    }
}
