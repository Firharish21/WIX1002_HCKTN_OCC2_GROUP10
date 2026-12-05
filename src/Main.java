/**
 * Main - entry point of SENsible, the student budget tracker.
 * Lets the user choose the Java Swing GUI or the Scanner text menu.
 * Both use the same backend classes and the same data files.
 *
 * Run options:  java Main            (asks which interface)
 *               java Main --gui      (opens the GUI directly)
 *               java Main --console  (opens the text menu directly)
 *
 * Track 8: Fintech & Personal Finance
 * SDG 1 (No Poverty) and SDG 8 (Decent Work and Economic Growth)
 */
public class Main {

    public static void main(String[] args) {
        BudgetApp app = new BudgetApp();

        if (args.length > 0 && args[0].equalsIgnoreCase("--gui")) {
            LoginFrame.open(app);
            return;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            app.run();
            return;
        }

        System.out.println("SENsible - Student Budget Tracker");
        System.out.println("1. Open graphical interface (Java Swing)");
        System.out.println("2. Use text menu");
        int choice = InputHelper.readInt("Choose: ", 1, 2);
        if (choice == 1) {
            LoginFrame.open(app);
        } else {
            app.run();
        }
    }
}
