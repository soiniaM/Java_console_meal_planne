package recipeplanner.mealPlan.console;

import org.fusesource.jansi.Ansi;
import recipeplanner.mealPlan.model.GroceryExpense;

import java.time.LocalDate;
import java.util.List;

import static org.fusesource.jansi.Ansi.ansi;

public class ExpenseConsole {

    private ManageExpenseConsole manageExpenseConsole = new ManageExpenseConsole();

    public void recordExpenses() {
        System.out.println(ansi().fg(Ansi.Color.CYAN).bold()
                .a("\n=== Track Grocery Expenses ===")
                .reset());
        LocalDate startDate = manageExpenseConsole.readDate("Enter start date (yyyy-MM-dd): ");
        LocalDate endDate = manageExpenseConsole.readDate("Enter end date (yyyy-MM-dd): ");
        if (endDate.isBefore(startDate)) {
            System.out.println(ansi().fg(Ansi.Color.RED)
                    .a("End date cannot be before start date.")
                    .reset());
            return;
        }

        List<GroceryExpense> purchases = manageExpenseConsole.recordExpenses(startDate, endDate);

        if (purchases.isEmpty()) {
            System.out.println("No purchases to record.");
            return;
        }

        manageExpenseConsole.displayPurchaseSummary(purchases);

        if (manageExpenseConsole.confirm("Save these expenses? (y/n): ")) {
            manageExpenseConsole.saveAllExpenses(purchases);

            System.out.println(ansi().fg(Ansi.Color.GREEN)
                    .a("Expenses saved successfully.")
                    .reset());
        } else {
            System.out.println(ansi().fg(Ansi.Color.YELLOW)
                    .a("Expense saving cancelled.")
                    .reset());
        }

    }

}