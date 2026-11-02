package recipeplanner.mealPlan.ui_helper;

import static org.fusesource.jansi.Ansi.ansi;
import org.fusesource.jansi.Ansi;

import static org.fusesource.jansi.Ansi.ansi;

public class ConsoleUI {

    private static final String BORDER =
            "╔══════════════════════════════════════════════╗";
    private static final String FOOTER =
            "╚══════════════════════════════════════════════╝";
/*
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
    */

    public static void printOption(int number, String label) {
        System.out.println(
                ansi().fgBrightGreen()
                        .a(String.format("%02d", number))
                        .reset()
                        .a("  " + label)
        );
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println(ansi().fgBrightGreen().a(BORDER).reset());
        System.out.println(
                ansi().fgBrightGreen()
                        .a("║")
                        .reset()
                        .a(center(title, 46))
                        .fgBrightGreen()
                        .a("║")
                        .reset()
        );
        System.out.println(ansi().fgBrightGreen().a(FOOTER).reset());
    }

    public static void printMenuOption(int number, String label) {
        System.out.printf(
                "%s %s  %s%n",
                ansi().fgBrightCyan().a(String.format("%02d", number)).reset(),
                Ansi.ansi().fg(Ansi.Color.WHITE).a("›").reset(),
                label
        );
    }

    public static void printPrompt(String message) {
        System.out.print(
                ansi().fgBrightYellow().a(message).reset()
        );
    }

    public static void printSuccess(String message) {
        System.out.println(
                ansi().fgBrightGreen().a("✔ SUCCESS: ").reset()
                        .a(message)
        );
    }

    public static void printError(String message) {
        System.out.println(
                ansi().fgBrightRed().a("✘ ERROR: ").reset()
                        .a(message)
        );
    }

    public static void printInfo(String message) {
        System.out.println(
                ansi().fgBrightBlue().a("ℹ ").reset()
                        .a(message)
        );
    }

    private static String center(String text, int width) {
        int padding = Math.max(0, width - text.length());
        int left = padding / 2;
        int right = padding - left;

        return " ".repeat(left) + text + " ".repeat(right);
    }

}
