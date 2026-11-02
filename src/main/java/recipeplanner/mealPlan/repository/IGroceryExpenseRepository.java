package recipeplanner.mealPlan.repository;

import recipeplanner.mealPlan.model.GroceryExpense;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IGroceryExpenseRepository {

    List<GroceryExpense> findAll();

    void save(GroceryExpense expense);

    Optional<GroceryExpense> findById(int id);

    List<GroceryExpense> findByDateRange(LocalDate start, LocalDate end);

}