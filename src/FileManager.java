import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * FileManager - saves all application data to .txt files and loads it back
 * when the program starts. Fields in each line are separated by '|'.
 * See README.md for the exact file formats.
 */
public class FileManager {

    private String usersFile;
    private String transactionsFile;
    private String budgetsFile;
    private String categoriesFile;
    private String goalsFile;

    public FileManager(String dataFolder) {
        new File(dataFolder).mkdirs();
        goalsFile = dataFolder + "/goals.txt";
        usersFile = dataFolder + "/users.txt";
        transactionsFile = dataFolder + "/transactions.txt";
        budgetsFile = dataFolder + "/budgets.txt";
        categoriesFile = dataFolder + "/categories.txt";
    }

    // ------------------------------------------------------------ loading

    /** Loads users, categories, transactions and budgets from their files. */
    public void loadAll(UserManager users, BudgetTracker tracker) {
        loadUsers(users);
        loadCategories();
        loadTransactions(tracker);
        loadBudgets(tracker);
        loadGoals(tracker);
    }

    private void loadGoals(BudgetTracker tracker) {
        try (Scanner in = new Scanner(new File(goalsFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                try {
                    if (p.length != 5) throw new NumberFormatException();
                    tracker.addGoal(new SavingsGoal(p[0], p[1], Double.parseDouble(p[2]),
                            Double.parseDouble(p[3]), p[4]));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line in goals.txt: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            // no goals yet
        }
    }

    private void loadUsers(UserManager users) {
        try (Scanner in = new Scanner(new File(usersFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length != 3) {
                    System.out.println("Skipping bad line in users.txt: " + line);
                } else if (p[2].equals("ADMIN")) {
                    users.addUser(new Admin(p[0], p[1]));
                } else {
                    users.addUser(new Student(p[0], p[1]));
                }
            }
        } catch (FileNotFoundException e) {
            // first run: no users yet
        }
    }

    private void loadCategories() {
        Category.clear();
        try (Scanner in = new Scanner(new File(categoriesFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (!line.isEmpty()) {
                    Category.add(line);
                }
            }
        } catch (FileNotFoundException e) {
            // file missing: use the defaults below
        }
        if (Category.getCount() == 0) {
            Category.loadDefaults();
        }
    }

    private void loadTransactions(BudgetTracker tracker) {
        try (Scanner in = new Scanner(new File(transactionsFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                try {
                    if (p.length != 7) throw new NumberFormatException();
                    double amount = Double.parseDouble(p[4]);
                    if (p[0].equals("INCOME")) {
                        tracker.addTransaction(new Income(p[1], p[2], p[3], amount, p[5], p[6]));
                    } else if (p[0].equals("EXPENSE")) {
                        tracker.addTransaction(new Expense(p[1], p[2], p[3], amount, p[5], p[6]));
                    } else {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line in transactions.txt: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            // first run: no transactions yet
        }
    }

    private void loadBudgets(BudgetTracker tracker) {
        try (Scanner in = new Scanner(new File(budgetsFile))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                try {
                    if (p.length != 3) throw new NumberFormatException();
                    tracker.addBudget(new Budget(p[0], p[1], Double.parseDouble(p[2])));
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line in budgets.txt: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            // first run: no budgets yet
        }
    }

    // ------------------------------------------------------------ saving

    /** Saves everything. Called after every change and when the program exits. */
    public void saveAll(UserManager users, BudgetTracker tracker) {
        String text = "";
        for (int i = 0; i < users.getUserCount(); i++) {
            text += users.getUser(i).toFileString() + "\n";
        }
        writeFile(usersFile, text);

        text = "";
        for (int i = 0; i < Category.getCount(); i++) {
            text += Category.get(i) + "\n";
        }
        writeFile(categoriesFile, text);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tracker.getTransactionCount(); i++) {
            sb.append(tracker.getTransaction(i).toFileString()).append("\n");
        }
        writeFile(transactionsFile, sb.toString());

        text = "";
        for (int i = 0; i < tracker.getBudgetCount(); i++) {
            text += tracker.getBudget(i).toFileString() + "\n";
        }
        writeFile(budgetsFile, text);

        text = "";
        for (int i = 0; i < tracker.getGoalCount(); i++) {
            text += tracker.getGoal(i).toFileString() + "\n";
        }
        writeFile(goalsFile, text);
    }

    // ------------------------------------------------------------ general helpers

    /** Overwrites a file with the given text. Creates the folder if needed. */
    public boolean writeFile(String path, String content) {
        File parent = new File(path).getAbsoluteFile().getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            out.print(content);
            return true;
        } catch (IOException e) {
            System.out.println("Error: could not write " + path + " (" + e.getMessage() + ")");
            return false;
        }
    }

    /** Adds text to the end of a file (used for ai_log.txt). */
    public void appendToFile(String path, String content) {
        try (PrintWriter out = new PrintWriter(new FileWriter(path, true))) {
            out.print(content);
        } catch (IOException e) {
            System.out.println("Error: could not write " + path + " (" + e.getMessage() + ")");
        }
    }

    /** Reads a whole file, or returns null if it does not exist. */
    public String readFile(String path) {
        StringBuilder sb = new StringBuilder();
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                sb.append(in.nextLine()).append("\n");
            }
            return sb.toString();
        } catch (FileNotFoundException e) {
            return null;
        }
    }
}
