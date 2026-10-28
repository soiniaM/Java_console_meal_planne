package recipeplanner.mealPlan.ui;

import static org.fusesource.jansi.Ansi.ansi;

public class ConsoleUI {

    public static void printHeader(String title) {
        System.out.println();
        System.out.println(
                ansi().fgBrightGreen()
                        .a("========================================")
                        .reset()
        );

        System.out.println(
                ansi().fgBrightGreen()
                        .a("       " + title)
                        .reset()
        );

        System.out.println(
                ansi().fgBrightGreen()
                        .a("========================================")
                        .reset()
        );
    }

    public static void printOption(int number, String label) {
        System.out.println(
                ansi().fgBrightGreen()
                        .a(String.format("%02d", number))
                        .reset()
                        .a("  " + label)
        );
    }

    public static void printSuccess(String message) {
        System.out.println(
                ansi().fgGreen().a("SUCCESS: ").reset()
                        .a(message)
        );
    }

    public static void printError(String message) {
        System.out.println(
                ansi().fgRed().a("ERROR: ").reset()
                        .a(message)
        );
    }
}
