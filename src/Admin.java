/**
 * Admin - manages the system. Overrides showMenu() with admin tasks:
 * viewing users, adding expense categories, resetting passwords,
 * deleting accounts and reading the AI log.
 */
public class Admin extends User {

    public Admin(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    /** Opens the admin GUI window. */
    @Override
    public javax.swing.JFrame openDashboard(BudgetApp app) {
        return new AdminFrame(app, this);
    }

    /** The admin menu loop. */
    @Override
    public void showMenu(BudgetApp app) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=============== ADMIN MENU (" + username + ") ===============");
            System.out.println("1. View all users");
            System.out.println("2. View / add expense categories");
            System.out.println("3. Reset a student's password");
            System.out.println("4. Delete a student and their data");
            System.out.println("5. View AI log");
            System.out.println("0. Log out");
            int choice = InputHelper.readInt("Choose: ", 0, 5);
            switch (choice) {
                case 1: viewUsers(app); break;
                case 2: manageCategories(app); break;
                case 3: resetPassword(app); break;
                case 4: deleteStudent(app); break;
                case 5: viewAILog(app); break;
                case 0: running = false; break;
            }
        }
    }

    /** Lists every user with their role, number of transactions and balance. */
    private void viewUsers(BudgetApp app) {
        UserManager um = app.getUserManager();
        BudgetTracker tracker = app.getTracker();
        System.out.printf("%n%-16s %-8s %13s %12s%n", "Username", "Role", "Transactions", "Balance");
        for (int i = 0; i < um.getUserCount(); i++) {
            User u = um.getUser(i);
            System.out.printf("%-16s %-8s %13d %12s%n", u.getUsername(), u.getRole(),
                    tracker.countTransactionsFor(u.getUsername()),
                    InputHelper.formatRM(tracker.getBalance(u.getUsername())));
        }
        System.out.println(um.getUserCount() + " user(s).");
    }

    /** Shows the category list and lets the admin add a new one. */
    private void manageCategories(BudgetApp app) {
        System.out.println("\nCurrent categories:");
        for (int i = 0; i < Category.getCount(); i++) {
            System.out.println("  " + (i + 1) + ". " + Category.get(i));
        }
        if (InputHelper.readYesNo("Add a new category?")) {
            String name = InputHelper.readText("Category name: ");
            if (Category.add(name)) {
                app.save();
                System.out.println("Category added.");
            } else {
                System.out.println("Category already exists or the list is full.");
            }
        }
    }

    /** Sets a new password for a student. */
    private void resetPassword(BudgetApp app) {
        User u = findStudent(app);
        if (u == null) return;
        String newPass = InputHelper.readLine("New password (at least 4 characters): ");
        if (newPass.length() < 4 || newPass.contains("|")) {
            System.out.println("Password must be at least 4 characters and cannot contain '|'.");
            return;
        }
        u.setPassword(newPass);
        app.save();
        System.out.println("Password reset for " + u.getUsername() + ".");
    }

    /** Deletes a student account together with all their transactions and budgets. */
    private void deleteStudent(BudgetApp app) {
        User u = findStudent(app);
        if (u == null) return;
        if (InputHelper.readYesNo("Delete " + u.getUsername() + " and ALL their data? This cannot be undone.")) {
            int removed = app.getTracker().deleteAllForUser(u.getUsername());
            app.getUserManager().removeUser(u.getUsername());
            app.save();
            System.out.println("Deleted " + u.getUsername() + " and " + removed + " transaction(s).");
        }
    }

    /** Asks for a username and returns the student, or null (admins cannot be changed here). */
    private User findStudent(BudgetApp app) {
        String name = InputHelper.readText("Student username: ");
        User u = app.getUserManager().findUser(name);
        if (u == null) {
            System.out.println("User not found.");
            return null;
        }
        if (!(u instanceof Student)) {
            System.out.println("This option only works on student accounts.");
            return null;
        }
        return u;
    }

    /** Prints the AI log file. */
    private void viewAILog(BudgetApp app) {
        String log = app.getFileManager().readFile("ai_log.txt");
        if (log == null || log.isEmpty()) {
            System.out.println("The AI log is empty.");
        } else {
            System.out.println("\n----- ai_log.txt -----");
            System.out.print(log);
        }
    }
}
