
package recipeplanner.mealPlan.service;

import recipeplanner.mealPlan.model.GroceryExpense;
import recipeplanner.mealPlan.repository.GroceryExpenseRepository;
import recipeplanner.mealPlan.repository.IGroceryExpenseRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ExpenseService implements IExpenseService {

    private final IGroceryExpenseRepository expenseRepository = GroceryExpenseRepository.getInstance();

    @Override
    public List<GroceryExpense> findAll() {
        return expenseRepository.findAll();
    }

    @Override
    public void save(GroceryExpense expense) {
        expenseRepository.save(expense);
    }

    @Override
    public void saveAll(List<GroceryExpense> expenses) {
        expenses.forEach(expenseRepository::save);

    }

    @Override
    public BigDecimal calculateTotal(List<GroceryExpense> expenses) {
        return expenses.stream()
                .map(GroceryExpense::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Map<LocalDate, BigDecimal> calculateWeeklyExpenses(List<GroceryExpense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getPurchaseDate()
                                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                        TreeMap::new,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                GroceryExpense::getPrice,
                                BigDecimal::add
                        )

                ));
    }

    @Override
    public BigDecimal calculateAverageWeeklyExpense(Map<LocalDate, BigDecimal> weeklyExpenses) {

        if (weeklyExpenses.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = weeklyExpenses.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(weeklyExpenses.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

}