/**
 * Category - keeps the list of expense categories in a plain String array.
 * Admins can add new categories; the list is saved in categories.txt.
 */
public class Category {

    private static final String[] DEFAULTS = {
        "Food", "Transport", "Entertainment", "Shopping", "Bills", "Education", "Others"
    };

    private static String[] names = new String[30];
    private static int count = 0;

    /** Loads the default categories (used when categories.txt does not exist). */
    public static void loadDefaults() {
        count = 0;
        for (int i = 0; i < DEFAULTS.length; i++) {
            add(DEFAULTS[i]);
        }
    }

    /** Removes all categories (used before loading from file). */
    public static void clear() {
        count = 0;
    }

    /** Adds a category. Returns false if it already exists or the array is full. */
    public static boolean add(String name) {
        if (exists(name) || count == names.length) {
            return false;
        }
        names[count] = name;
        count++;
        return true;
    }

    /** Checks whether a category name is already in the list (ignores case). */
    public static boolean exists(String name) {
        for (int i = 0; i < count; i++) {
            if (names[i].equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public static int getCount() {
        return count;
    }

    public static String get(int index) {
        return names[index];
    }

    /** Shows the numbered list and lets the user pick one category. */
    public static String choose() {
        for (int i = 0; i < count; i++) {
            System.out.println("  " + (i + 1) + ". " + names[i]);
        }
        int choice = InputHelper.readInt("Category: ", 1, count);
        return names[choice - 1];
    }
}
