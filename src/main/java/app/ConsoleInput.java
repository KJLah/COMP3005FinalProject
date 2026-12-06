package app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Small helpers for reading console input. Shared by all role menus. */
public final class ConsoleInput {

    // Uses the same Scanner as Main/AdminMenu (two Scanners on System.in would clash)
    private static Scanner IN = new Scanner(System.in);

    private ConsoleInput() { }

    public static void use(Scanner scanner) { IN = scanner; }

    public static String line(String prompt) {
        System.out.print(prompt);
        return IN.hasNextLine() ? IN.nextLine().trim() : "0";
    }

    /** Returns null if the user just presses Enter. */
    public static String optional(String prompt) {
        String s = line(prompt);
        return s.isEmpty() ? null : s;
    }

    public static int intValue(String prompt) {
        while (true) {
            String s = line(prompt);
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("  Please enter a whole number."); }
        }
    }

    public static Integer optionalInt(String prompt) {
        while (true) {
            String s = optional(prompt);
            if (s == null) return null;
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("  Please enter a whole number, or press Enter to skip."); }
        }
    }

    public static Double optionalDouble(String prompt) {
        while (true) {
            String s = optional(prompt);
            if (s == null) return null;
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.println("  Please enter a number, or press Enter to skip."); }
        }
    }

    public static double doubleValue(String prompt) {
        while (true) {
            Double d = optionalDouble(prompt);
            if (d != null) return d;
            System.out.println("  A value is required.");
        }
    }

    /** Format YYYY-MM-DD; Enter to skip. */
    public static LocalDate optionalDate(String prompt) {
        while (true) {
            String s = optional(prompt);
            if (s == null) return null;
            try { return LocalDate.parse(s); }
            catch (DateTimeParseException e) { System.out.println("  Use the format YYYY-MM-DD."); }
        }
    }

    public static void pause() { line("\nPress Enter to continue..."); }
}