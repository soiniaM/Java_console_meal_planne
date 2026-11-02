package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.infrastructure.AppData;
import recipeplanner.mealPlan.infrastructure.ExpenseCsvManager;
import recipeplanner.mealPlan.model.GroceryExpense;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class GroceryExpenseRepository implements IGroceryExpenseRepository {

    private final ExpenseCsvManager csvManager= new ExpenseCsvManager();
    private static GroceryExpenseRepository instance;

    private GroceryExpenseRepository() {}

    public static IGroceryExpenseRepository getInstance() {
        if (instance == null) {
            instance = new GroceryExpenseRepository();
        }
        return instance;
    }

    @Override
    public List<GroceryExpense> findAll() {
        return AppData.expenses;
    }

    @Override
    public void save(GroceryExpense expense) {
        csvManager.writeExpenseInFile(expense);
        AppData.expenses.add(expense);
    }

    @Override
    public Optional<GroceryExpense> findById(int id) {
        return Optional.empty();
    }

    @Override
    public List<GroceryExpense> findByDateRange(LocalDate start, LocalDate end) {
        return List.of();
    }

}
