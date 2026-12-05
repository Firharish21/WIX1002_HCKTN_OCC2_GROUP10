import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * InputHelper - reads and validates all keyboard input with one shared Scanner.
 * Every method keeps asking until the input is valid, so wrong input
 * never crashes the program. Also has small formatting helpers.
 */
public class InputHelper {

    private static final Scanner sc = new Scanner(System.in);

    /** Reads one trimmed line. Exits cleanly if the input stream is closed. */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            System.out.println("\nInput closed. Exiting.");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    /** Reads non-empty text. The '|' character is replaced because it separates fields in our files. */
    public static String readText(String prompt) {
        while (true) {
            String s = readLine(prompt).replace("|", "/");
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  Input cannot be empty.");
        }
    }

    /** Reads optional text. Returns "-" when the user leaves it blank. */
    public static String readOptionalText(String prompt) {
        String s = readLine(prompt).replace("|", "/");
        return s.isEmpty() ? "-" : s;
    }

    /** Reads a whole number between min and max (inclusive). */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int value = Integer.parseInt(s);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  That is not a valid number. Please try again.");
            }
        }
    }

    /** Reads a positive money amount, rounded to 2 decimal places. */
    public static double readAmount(String prompt) {
        while (true) {
            String s = readLine(prompt).replace("RM", "").replace("rm", "").trim();
            try {
                double value = Double.parseDouble(s);
                validateAmount(value);
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number, e.g. 12.50");
            } catch (InvalidAmountException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    /** Throws InvalidAmountException if the amount is not acceptable. */
    public static void validateAmount(double value) throws InvalidAmountException {
        if (Double.isNaN(value) || value <= 0) {
            throw new InvalidAmountException("Amount must be more than RM0.");
        }
        if (value > 1000000) {
            throw new InvalidAmountException("Amount is too large (max RM1,000,000).");
        }
    }

    /** Reads a date in YYYY-MM-DD format. Blank input means today. */
    public static String readDate(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return today();
            }
            try {
                return LocalDate.parse(s).toString();
            } catch (DateTimeParseException e) {
                System.out.println("  Use the format YYYY-MM-DD, e.g. 2026-12-04");
            }
        }
    }

    /** Reads a month in YYYY-MM format. Blank input means the current month. */
    public static String readMonth(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) {
                return currentMonth();
            }
            if (s.matches("\\d{4}-(0[1-9]|1[0-2])")) {
                return s;
            }
            System.out.println("  Use the format YYYY-MM, e.g. 2026-12");
        }
    }

    /** Reads a yes/no answer. */
    public static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) {
                return true;
            }
            if (s.equals("n") || s.equals("no")) {
                return false;
            }
            System.out.println("  Please type y or n.");
        }
    }

    /** Today's date as YYYY-MM-DD. */
    public static String today() {
        return LocalDate.now().toString();
    }

    /** The current month as YYYY-MM. */
    public static String currentMonth() {
        return today().substring(0, 7);
    }

    /** The current date and time, used in logs and reports. */
    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** Formats money, e.g. RM12.50 */
    public static String formatRM(double value) {
        return String.format("RM%.2f", value);
    }

    /** Formats money with a + or - sign, e.g. +RM12.50 / -RM4.00 (method overloading). */
    public static String formatRM(double value, boolean withSign) {
        if (!withSign) {
            return formatRM(value);
        }
        return (value < 0 ? "-" : "+") + formatRM(Math.abs(value));
    }

    /** Builds a simple text bar, e.g. ##########, for a percentage. */
    public static String bar(double percent, int width) {
        int filled = (int) Math.round(percent / 100.0 * width);
        if (filled > width) {
            filled = width;
        }
        String result = "";
        for (int i = 0; i < filled; i++) {
            result += "#";
        }
        return result;
    }
}
