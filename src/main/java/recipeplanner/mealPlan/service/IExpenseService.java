
package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.GroceryExpense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IExpenseService {

    List<GroceryExpense> findAll();

    void save(GroceryExpense expense);

    void saveAll(List<GroceryExpense> expenses);

    BigDecimal calculateTotal(List<GroceryExpense> expenses);

    Map<LocalDate, BigDecimal> calculateWeeklyExpenses(
            List<GroceryExpense> expenses);

    BigDecimal calculateAverageWeeklyExpense(
            Map<LocalDate, BigDecimal> weeklyExpenses);

}
