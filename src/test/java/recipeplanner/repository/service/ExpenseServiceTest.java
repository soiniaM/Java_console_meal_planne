package recipeplanner.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import recipeplanner.mealPlan.model.GroceryExpense;
import recipeplanner.mealPlan.repository.GroceryExpenseRepository;
import recipeplanner.mealPlan.repository.IGroceryExpenseRepository;
import recipeplanner.mealPlan.service.ExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {
    @Mock
    GroceryExpenseRepository expenseRepository;
    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void calculateTotal_shouldReturnSumOfAllExpenses() {

        // Arrange
        List<GroceryExpense> expenses = List.of(
                createExpense("12.50", "Rice"),
                createExpense("25.75", "Milk"),
                createExpense("10.25", "Eggs")
        );

        // Act
        BigDecimal result = expenseService.calculateTotal(expenses);

        // Assert
        assertEquals(0, new BigDecimal("48.50").compareTo(result));
    }

    @Test
    void calculateTotal_shouldReturnZero_whenExpensesAreEmpty() {

        // Arrange
        List<GroceryExpense> expenses = List.of();

        // Act
        BigDecimal result = expenseService.calculateTotal(expenses);

        // Assert
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateAverageWeeklyExpense_shouldReturnCorrectAverage() {
        // Arrange
        Map<LocalDate, BigDecimal> weeklyExpenses = getWeeklyExpenses();

        // Act
        BigDecimal result = expenseService.calculateAverageWeeklyExpense(weeklyExpenses);

        // Assert
        assertEquals(0, new BigDecimal("75.15").compareTo(result));
    }

    @Test
    void calculateAverageWeeklyExpense_shouldReturnZero_whenMapIsEmpty() {
        // Arrange
        Map<LocalDate, BigDecimal> weeklyExpenses = new HashMap<>();

        // Act
        BigDecimal result = expenseService.calculateAverageWeeklyExpense(weeklyExpenses);

        // Assert
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void save() {

        //Arrange
        IGroceryExpenseRepository repository =
                Mockito.mock(IGroceryExpenseRepository.class);

        GroceryExpense expense = new GroceryExpense(
                new BigDecimal("72.45"), "kg", 2026, "Milk",
                LocalDate.of(2026, 9, 14));

        try (MockedStatic<GroceryExpenseRepository> mockedStatic =
                     Mockito.mockStatic(GroceryExpenseRepository.class)) {

            mockedStatic.when(GroceryExpenseRepository::getInstance)
                    .thenReturn(repository);
            ExpenseService service = new ExpenseService();

        //Act
            service.save(expense);
        // Assert
         verify(repository).save(expense);
    }
}

    @Test
    void shouldSaveAllGroceryExpenses() {

        // Arrange
        List<GroceryExpense> expenses = List.of(
                new GroceryExpense(),
                new GroceryExpense(),
                new GroceryExpense()
        );

        GroceryExpenseRepository repository =
                Mockito.mock(GroceryExpenseRepository.class);

        try (MockedStatic<GroceryExpenseRepository> mockedStatic =
                     Mockito.mockStatic(GroceryExpenseRepository.class)) {

            mockedStatic.when(GroceryExpenseRepository::getInstance)
                    .thenReturn(repository);

            ExpenseService expenseService = new ExpenseService();

            // Act
            expenseService.saveAll(expenses);

            // Assert
            verify(repository, times(3)).save(any(GroceryExpense.class));

            for (GroceryExpense expense : expenses) {
                verify(repository).save(expense);
            }
        }
    }
    @Test
    void shouldNotCallSaveWhenExpenseListIsEmpty() {

        // Arrange
        GroceryExpenseRepository repository =
                Mockito.mock(GroceryExpenseRepository.class);

        try (MockedStatic<GroceryExpenseRepository> mockedStatic =
                     Mockito.mockStatic(GroceryExpenseRepository.class)) {

            mockedStatic.when(GroceryExpenseRepository::getInstance)
                    .thenReturn(repository);

            ExpenseService expenseService = new ExpenseService();

            // Act
            expenseService.saveAll(List.of());

            // Assert
            verify(repository, never()).save(any(GroceryExpense.class));
        }
    }

    @Test
    void calculateAverageWeeklyExpense_shouldRoundToTwoDecimalPlaces() {

        // Arrange
        Map<LocalDate, BigDecimal> weeklyExpenses = new HashMap<>();

        weeklyExpenses.put(
                LocalDate.of(2026, 9, 14),
                new BigDecimal("10.00"));

        weeklyExpenses.put(
                LocalDate.of(2026, 9, 21),
                new BigDecimal("10.01"));

        // Act
        BigDecimal result =
                expenseService.calculateAverageWeeklyExpense(weeklyExpenses);

        // Assert
        assertEquals(
                0,
                new BigDecimal("10.01").compareTo(result)
        );
    }

    @Test
    void shouldReturnAllGroceryExpenses(){
        // Arrange
        List<GroceryExpense> expenses = List.of(
                new GroceryExpense(),
                new GroceryExpense()
        );

        IGroceryExpenseRepository repository =
                Mockito.mock(IGroceryExpenseRepository.class);

        try (MockedStatic<GroceryExpenseRepository> mockedStatic =
                     Mockito.mockStatic(GroceryExpenseRepository.class)) {


            mockedStatic.when(GroceryExpenseRepository::getInstance)
                    .thenReturn( repository);

            when(repository.findAll()).thenReturn(expenses);

            ExpenseService expenseService = new ExpenseService();

            // Act
            List<GroceryExpense> result = expenseService.findAll();

            // Assert
            assertEquals(expenses, result);
            verify(repository).findAll();
        }
    }

    @Test
    void shouldReturnEmptyListWhenNoExpensesExist() {

        // Arrange

        IGroceryExpenseRepository repository =
                Mockito.mock(IGroceryExpenseRepository.class);

        try (MockedStatic<GroceryExpenseRepository> mockedStatic =
                     Mockito.mockStatic(GroceryExpenseRepository.class)) {

            mockedStatic.when(GroceryExpenseRepository::getInstance)
                    .thenReturn(repository);

            when(repository.findAll()).thenReturn(List.of());
            ExpenseService expenseService = new ExpenseService();

            // Act
            List<GroceryExpense> result = expenseService.findAll();

            // Assert
            assertTrue(result.isEmpty());
            verify(repository).findAll();
        }

    }

    private GroceryExpense createExpense(String price, String ingredientName) {
        return new GroceryExpense(
                new BigDecimal(price),
                "kg",
                1.0,
                ingredientName,
                LocalDate.of(2026, 10, 28)
        );
    }

    private Map<LocalDate, BigDecimal> getWeeklyExpenses() {
        Map<LocalDate, BigDecimal> weeklyExpenses = new HashMap<>();

        weeklyExpenses.put(
                LocalDate.of(2026, 9, 14), new BigDecimal("72.45"));
        weeklyExpenses.put(
                LocalDate.of(2026, 9, 21), new BigDecimal("85.20"));
        weeklyExpenses.put(
                LocalDate.of(2026, 9, 28), new BigDecimal("67.80"));
        return weeklyExpenses;
    }
    @Test
    void calculateWeeklyExpenses_shouldReturnWeeksInChronologicalOrder() {

        // Arrange
        List<GroceryExpense> expenses = List.of(
                new GroceryExpense(
                        new BigDecimal("30.00"), "kg", 1.0,
                        "Rice", LocalDate.of(2026, 9, 28)),
                new GroceryExpense(
                        new BigDecimal("10.00"), "kg", 1.0,
                        "Milk", LocalDate.of(2026, 9, 14)),
                new GroceryExpense(
                        new BigDecimal("20.00"), "kg", 1.0,
                        "Eggs", LocalDate.of(2026, 9, 21))
        );

        // Act
        Map<LocalDate, BigDecimal> result =
                expenseService.calculateWeeklyExpenses(expenses);

        // Assert
        assertEquals(
                List.of(
                        LocalDate.of(2026, 9, 14),
                        LocalDate.of(2026, 9, 21),
                        LocalDate.of(2026, 9, 28)
                ),
                List.copyOf(result.keySet())
        );
    }

    @Test
    void calculateWeeklyExpenses_shouldReturnEmptyMapWhenNoExpensesExist() {

        // Arrange
        List<GroceryExpense> expenses = List.of();

        // Act
        Map<LocalDate, BigDecimal> result =
                expenseService.calculateWeeklyExpenses(expenses);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void calculateWeeklyExpenses_shouldGroupExpensesByWeek() {

        // Arrange
        List<GroceryExpense> expenses = List.of(
                new GroceryExpense(
                        new BigDecimal("20.00"), "kg", 1.0,
                        "Rice", LocalDate.of(2026, 9, 14)),
                new GroceryExpense(
                        new BigDecimal("15.00"), "litres", 1.0,
                        "Milk", LocalDate.of(2026, 9, 16)),
                new GroceryExpense(
                        new BigDecimal("10.00"), "pieces", 1.0,
                        "Eggs", LocalDate.of(2026, 9, 20))
        );

        // Act
        Map<LocalDate, BigDecimal> result =
                expenseService.calculateWeeklyExpenses(expenses);

        // Assert
        assertEquals(1, result.size());

        assertEquals(
                0,
                new BigDecimal("45.00").compareTo(
                        result.get(LocalDate.of(2026, 9, 14)))
        );
    }

    @Test
    void calculateWeeklyExpenses_shouldSeparateExpensesByWeek() {

        // Arrange
        List<GroceryExpense> expenses = List.of(
                new GroceryExpense(
                        new BigDecimal("20.00"), "kg", 1.0,
                        "Rice", LocalDate.of(2026, 9, 14)),
                new GroceryExpense(
                        new BigDecimal("30.00"), "kg", 1.0,
                        "Rice", LocalDate.of(2026, 9, 21)),
                new GroceryExpense(
                        new BigDecimal("15.00"), "litres", 1.0,
                        "Milk", LocalDate.of(2026, 9, 28))
        );

        // Act
        Map<LocalDate, BigDecimal> result =
                expenseService.calculateWeeklyExpenses(expenses);

        // Assert
        assertEquals(3, result.size());

        assertEquals(0, new BigDecimal("20.00").compareTo(
                result.get(LocalDate.of(2026, 9, 14))));

        assertEquals(0, new BigDecimal("30.00").compareTo(
                result.get(LocalDate.of(2026, 9, 21))));

        assertEquals(0, new BigDecimal("15.00").compareTo(
                result.get(LocalDate.of(2026, 9, 28))));
    }

}
