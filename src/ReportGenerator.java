/**
 * ReportGenerator - builds text summaries from the tracker's data:
 * the monthly report (saved to the reports folder), the short summary
 * sent to the AI, and the offline tip used when the AI is unavailable.
 */
public class ReportGenerator {

    private BudgetTracker tracker;

    public ReportGenerator(BudgetTracker tracker) {
        this.tracker = tracker;
    }

    /** Builds the full monthly report for a student. */
    public String buildMonthlyReport(String username, String month) {
        double income = tracker.getTotalIncome(username, month);
        double expense = tracker.getTotalExpense(username, month);
        StringBuilder sb = new StringBuilder();

        sb.append("==================================================\n");
        sb.append("        SENsible - STUDENT MONTHLY REPORT\n");
        sb.append("==================================================\n");
        sb.append("User      : ").append(username).append("\n");
        sb.append("Month     : ").append(month).append("\n");
        sb.append("Generated : ").append(InputHelper.now()).append("\n\n");

        sb.append(String.format("Total income     : %12s%n", InputHelper.formatRM(income)));
        sb.append(String.format("Total expenses   : %12s%n", InputHelper.formatRM(expense)));
        sb.append(String.format("Net this month   : %12s%n", InputHelper.formatRM(income - expense)));
        sb.append(String.format("Overall balance  : %12s%n%n", InputHelper.formatRM(tracker.getBalance(username))));

        sb.append(budgetStatus(username, month)).append("\n\n");

        sb.append("--- Spending by category ---\n");
        sb.append(categoryTable(username, month)).append("\n");

        sb.append("--- Savings goals ---\n");
        SavingsGoal[] goals = tracker.getGoalsFor(username);
        if (goals.length == 0) {
            sb.append("(none)\n");
        }
        for (int i = 0; i < goals.length; i++) {
            sb.append(goals[i]).append("\n");
        }
        sb.append("\n");

        sb.append("--- Transactions ---\n");
        Transaction[] list = tracker.getTransactionsFor(username, month);
        if (list.length == 0) {
            sb.append("(none)\n");
        } else {
            sb.append(Transaction.header()).append("\n");
            for (int i = 0; i < list.length; i++) {
                sb.append(list[i]).append("\n");
            }
        }
        sb.append("==================================================\n");
        return sb.toString();
    }

    /** One line describing the budget status of a month. */
    public String budgetStatus(String username, String month) {
        Budget b = tracker.findBudget(username, month);
        if (b == null) {
            return "Budget           : not set";
        }
        double spent = tracker.getTotalExpense(username, month);
        String status = b.isExceeded(spent)
                ? "EXCEEDED by " + InputHelper.formatRM(-b.getRemaining(spent))
                : InputHelper.formatRM(b.getRemaining(spent)) + " left";
        return String.format("Budget           : %s (%.1f%% used, %s)",
                InputHelper.formatRM(b.getLimit()), b.percentUsed(spent), status);
    }

    /** Table of expenses per category with percentage bars. */
    public String categoryTable(String username, String month) {
        double total = tracker.getTotalExpense(username, month);
        if (total == 0) {
            return "(no expenses)\n";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Category.getCount(); i++) {
            String cat = Category.get(i);
            double amount = tracker.getExpenseByCategory(username, month, cat);
            if (amount > 0) {
                double pct = amount / total * 100;
                sb.append(String.format("%-15s %10s %6.1f%%  %s%n",
                        cat, InputHelper.formatRM(amount), pct, InputHelper.bar(pct, 20)));
            }
        }
        return sb.toString();
    }

    /** Short plain-text summary of a month, used inside the AI prompt. */
    public String buildAISummary(String username, String month) {
        StringBuilder sb = new StringBuilder();
        sb.append("Month: ").append(month).append("\n");
        sb.append("Total income: ").append(InputHelper.formatRM(tracker.getTotalIncome(username, month))).append("\n");
        sb.append("Total expenses: ").append(InputHelper.formatRM(tracker.getTotalExpense(username, month))).append("\n");
        Budget b = tracker.findBudget(username, month);
        sb.append("Monthly budget: ").append(b == null ? "not set" : InputHelper.formatRM(b.getLimit())).append("\n");
        if (b != null && b.getLimit() > 0) {
            // work the numbers out here so the AI does not have to do the maths
            double spent = tracker.getTotalExpense(username, month);
            double left = b.getLimit() - spent;
            sb.append(left >= 0 ? "Budget left this month: " + InputHelper.formatRM(left)
                                : "Over budget by: " + InputHelper.formatRM(-left));
            sb.append(" (").append(Math.round(spent * 100 / b.getLimit())).append("% of budget used)\n");
        }
        sb.append("Current balance: ").append(InputHelper.formatRM(tracker.getBalance(username))).append("\n");
        sb.append("Spending by category:\n");
        for (int i = 0; i < Category.getCount(); i++) {
            double amount = tracker.getExpenseByCategory(username, month, Category.get(i));
            if (amount > 0) {
                sb.append("- ").append(Category.get(i)).append(": ").append(InputHelper.formatRM(amount)).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Income and expense totals for the last `count` months ending at endMonth.
     * Returns a 2D array: result[i][0] = income, result[i][1] = expenses of month i (oldest first).
     */
    public double[][] getMonthlyTrend(String username, String endMonth, int count) {
        String[] months = monthLabels(endMonth, count);
        double[][] data = new double[count][2];
        for (int i = 0; i < count; i++) {
            data[i][0] = tracker.getTotalIncome(username, months[i]);
            data[i][1] = tracker.getTotalExpense(username, months[i]);
        }
        return data;
    }

    /** The `count` months up to endMonth, oldest first, e.g. 2026-07 ... 2026-12. */
    public static String[] monthLabels(String endMonth, int count) {
        java.time.YearMonth end = java.time.YearMonth.parse(endMonth);
        String[] months = new String[count];
        for (int i = 0; i < count; i++) {
            months[i] = end.minusMonths(count - 1 - i).toString();
        }
        return months;
    }

    /** Simple rule-based advice shown when the AI is not available. */
    public String buildOfflineTip(String username, String month) {
        double total = tracker.getTotalExpense(username, month);
        String biggest = null;
        double biggestAmount = 0;
        for (int i = 0; i < Category.getCount(); i++) {
            double amount = tracker.getExpenseByCategory(username, month, Category.get(i));
            if (amount > biggestAmount) {
                biggestAmount = amount;
                biggest = Category.get(i);
            }
        }

        StringBuilder sb = new StringBuilder();
        if (biggest != null) {
            sb.append(String.format("- Your biggest expense is %s (%s, %.0f%% of spending). "
                    + "Cutting it by 10%% saves %s a month.%n",
                    biggest, InputHelper.formatRM(biggestAmount), biggestAmount / total * 100,
                    InputHelper.formatRM(biggestAmount * 0.1)));
        }
        Budget b = tracker.findBudget(username, month);
        if (b == null) {
            sb.append("- Set a monthly budget so the app can warn you before you overspend.\n");
        } else if (b.isExceeded(total)) {
            sb.append("- You are over budget. Pause non-essential spending until next month.\n");
        }
        sb.append("- Save 10-20% of every allowance as soon as you receive it, before spending.\n");
        return sb.toString();
    }
}
