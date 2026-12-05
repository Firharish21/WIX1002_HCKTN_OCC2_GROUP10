/**
 * BudgetTracker - stores every transaction and budget in plain Java arrays,
 * each with its own int counter, and provides the add / search / delete /
 * total operations using loops. No Java collections are used.
 */
public class BudgetTracker {

    private Transaction[] transactions = new Transaction[100];
    private int transactionCount = 0;

    private Budget[] budgets = new Budget[50];
    private int budgetCount = 0;

    private SavingsGoal[] goals = new SavingsGoal[20];
    private int goalCount = 0;

    private int nextIdNumber = 1;   // used to create IDs like T0001

    // ------------------------------------------------------------ transactions

    /** Adds a transaction, making the array bigger if it is full. */
    public void addTransaction(Transaction t) {
        if (transactionCount == transactions.length) {
            Transaction[] bigger = new Transaction[transactions.length * 2];
            for (int i = 0; i < transactionCount; i++) {
                bigger[i] = transactions[i];
            }
            transactions = bigger;
        }
        transactions[transactionCount] = t;
        transactionCount++;

        // keep the ID counter ahead of every loaded or new ID
        int number = idNumber(t.getId());
        if (number >= nextIdNumber) {
            nextIdNumber = number + 1;
        }
    }

    /** Creates the next free transaction ID, e.g. T0012 */
    public String generateId() {
        return String.format("T%04d", nextIdNumber);
    }

    /** Reads the number part of an ID such as T0012. */
    private int idNumber(String id) {
        try {
            return Integer.parseInt(id.substring(1));
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            return 0;
        }
    }

    /** Finds a transaction by ID that belongs to the user, or returns null. */
    public Transaction findById(String id, String username) {
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getId().equalsIgnoreCase(id)
                    && transactions[i].getUsername().equals(username)) {
                return transactions[i];
            }
        }
        return null;
    }

    /** Deletes a user's transaction by ID by shifting the rest of the array left. */
    public boolean deleteTransaction(String id, String username) {
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getId().equalsIgnoreCase(id)
                    && transactions[i].getUsername().equals(username)) {
                for (int j = i; j < transactionCount - 1; j++) {
                    transactions[j] = transactions[j + 1];
                }
                transactionCount--;
                transactions[transactionCount] = null;
                return true;
            }
        }
        return false;
    }

    /** Deletes every transaction and budget of a user. Returns how many transactions were removed. */
    public int deleteAllForUser(String username) {
        int kept = 0;
        int removed = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUsername().equals(username)) {
                removed++;
            } else {
                transactions[kept] = transactions[i];
                kept++;
            }
        }
        for (int i = kept; i < transactionCount; i++) {
            transactions[i] = null;
        }
        transactionCount = kept;

        int keptBudgets = 0;
        for (int i = 0; i < budgetCount; i++) {
            if (!budgets[i].getUsername().equals(username)) {
                budgets[keptBudgets] = budgets[i];
                keptBudgets++;
            }
        }
        for (int i = keptBudgets; i < budgetCount; i++) {
            budgets[i] = null;
        }
        budgetCount = keptBudgets;
        deleteGoalsForUser(username);
        return removed;
    }

    /** True if the transaction belongs to the user and month (month == null means any month). */
    private boolean matches(Transaction t, String username, String month) {
        return t.getUsername().equals(username) && (month == null || t.getMonth().equals(month));
    }

    /** Returns a new array with the user's transactions for a month (null = all months). */
    public Transaction[] getTransactionsFor(String username, String month) {
        int found = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (matches(transactions[i], username, month)) {
                found++;
            }
        }
        Transaction[] result = new Transaction[found];
        int k = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (matches(transactions[i], username, month)) {
                result[k] = transactions[i];
                k++;
            }
        }
        return result;
    }

    /** Searches a user's transactions whose note or category/source contains the keyword. */
    public Transaction[] search(String username, String keyword) {
        String key = keyword.toLowerCase();
        Transaction[] all = getTransactionsFor(username, null);
        int found = 0;
        for (int i = 0; i < all.length; i++) {
            if (containsKeyword(all[i], key)) {
                found++;
            }
        }
        Transaction[] result = new Transaction[found];
        int k = 0;
        for (int i = 0; i < all.length; i++) {
            if (containsKeyword(all[i], key)) {
                result[k] = all[i];
                k++;
            }
        }
        return result;
    }

    private boolean containsKeyword(Transaction t, String key) {
        return t.getDescription().toLowerCase().contains(key)
                || t.getLabel().toLowerCase().contains(key)
                || t.getDate().contains(key);
    }

    /** Overall balance of a user: sum of all signed amounts (polymorphism). */
    public double getBalance(String username) {
        double balance = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUsername().equals(username)) {
                balance += transactions[i].getSignedAmount();
            }
        }
        return balance;
    }

    /** Total income of a user in a month. */
    public double getTotalIncome(String username, String month) {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i] instanceof Income && matches(transactions[i], username, month)) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    /** Total expenses of a user in a month. */
    public double getTotalExpense(String username, String month) {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i] instanceof Expense && matches(transactions[i], username, month)) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    /** Total expenses of a user in one category for a month. */
    public double getExpenseByCategory(String username, String month, String category) {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            Transaction t = transactions[i];
            if (t instanceof Expense && matches(t, username, month)
                    && ((Expense) t).getCategory().equalsIgnoreCase(category)) {
                total += t.getAmount();
            }
        }
        return total;
    }

    /** Number of transactions a user has. */
    public int countTransactionsFor(String username) {
        int count = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUsername().equals(username)) {
                count++;
            }
        }
        return count;
    }

    public int getTransactionCount() { return transactionCount; }
    public Transaction getTransaction(int index) { return transactions[index]; }

    // ------------------------------------------------------------ budgets

    /** Sets (or updates) the budget of a user for a month. */
    public void setBudget(String username, String month, double limit) {
        Budget existing = findBudget(username, month);
        if (existing != null) {
            existing.setLimit(limit);
        } else {
            addBudget(new Budget(username, month, limit));
        }
    }

    /** Adds a budget, making the array bigger if it is full. */
    public void addBudget(Budget b) {
        if (budgetCount == budgets.length) {
            Budget[] bigger = new Budget[budgets.length * 2];
            for (int i = 0; i < budgetCount; i++) {
                bigger[i] = budgets[i];
            }
            budgets = bigger;
        }
        budgets[budgetCount] = b;
        budgetCount++;
    }

    /** Finds a user's budget for a month, or returns null. */
    public Budget findBudget(String username, String month) {
        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUsername().equals(username) && budgets[i].getMonth().equals(month)) {
                return budgets[i];
            }
        }
        return null;
    }

    /**
     * Budget history: all of a user's budgets, newest month first.
     * First loop counts them, second loop copies them, then a bubble sort
     * orders them by month ("YYYY-MM" strings sort correctly with compareTo).
     */
    public Budget[] getBudgetsFor(String username) {
        int found = 0;
        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUsername().equals(username)) {
                found++;
            }
        }
        Budget[] result = new Budget[found];
        int k = 0;
        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUsername().equals(username)) {
                result[k] = budgets[i];
                k++;
            }
        }
        for (int i = 0; i < result.length - 1; i++) {
            for (int j = 0; j < result.length - 1 - i; j++) {
                if (result[j].getMonth().compareTo(result[j + 1].getMonth()) < 0) {
                    Budget temp = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = temp;
                }
            }
        }
        return result;
    }

    public int getBudgetCount() { return budgetCount; }
    public Budget getBudget(int index) { return budgets[index]; }

    /** The user's newest transactions first, at most `limit` of them. */
    public Transaction[] getRecentTransactions(String username, int limit) {
        Transaction[] all = getTransactionsFor(username, null);
        int size = Math.min(limit, all.length);
        Transaction[] recent = new Transaction[size];
        for (int i = 0; i < size; i++) {
            recent[i] = all[all.length - 1 - i];   // walk backwards from the newest
        }
        return recent;
    }

    // ------------------------------------------------------------ savings goals

    /** Adds a savings goal, making the array bigger if it is full. */
    public void addGoal(SavingsGoal g) {
        if (goalCount == goals.length) {
            SavingsGoal[] bigger = new SavingsGoal[goals.length * 2];
            for (int i = 0; i < goalCount; i++) {
                bigger[i] = goals[i];
            }
            goals = bigger;
        }
        goals[goalCount] = g;
        goalCount++;
    }

    /** Finds a user's goal by name (ignores case), or returns null. */
    public SavingsGoal findGoal(String username, String name) {
        for (int i = 0; i < goalCount; i++) {
            if (goals[i].getUsername().equals(username) && goals[i].getName().equalsIgnoreCase(name)) {
                return goals[i];
            }
        }
        return null;
    }

    /** Returns a new array with all goals of a user. */
    public SavingsGoal[] getGoalsFor(String username) {
        int found = 0;
        for (int i = 0; i < goalCount; i++) {
            if (goals[i].getUsername().equals(username)) found++;
        }
        SavingsGoal[] result = new SavingsGoal[found];
        int k = 0;
        for (int i = 0; i < goalCount; i++) {
            if (goals[i].getUsername().equals(username)) {
                result[k] = goals[i];
                k++;
            }
        }
        return result;
    }

    /** Deletes a user's goal by shifting the rest of the array left. */
    public boolean deleteGoal(String username, String name) {
        for (int i = 0; i < goalCount; i++) {
            if (goals[i].getUsername().equals(username) && goals[i].getName().equalsIgnoreCase(name)) {
                for (int j = i; j < goalCount - 1; j++) {
                    goals[j] = goals[j + 1];
                }
                goalCount--;
                goals[goalCount] = null;
                return true;
            }
        }
        return false;
    }

    /** Deletes every goal of a user (used when an admin deletes a student). */
    public void deleteGoalsForUser(String username) {
        int kept = 0;
        for (int i = 0; i < goalCount; i++) {
            if (!goals[i].getUsername().equals(username)) {
                goals[kept] = goals[i];
                kept++;
            }
        }
        for (int i = kept; i < goalCount; i++) {
            goals[i] = null;
        }
        goalCount = kept;
    }

    public int getGoalCount() { return goalCount; }
    public SavingsGoal getGoal(int index) { return goals[index]; }
}
