/**
 * Student - the main user of the app. Overrides showMenu() with the
 * budgeting menu: income, expenses, balance, budget, categories,
 * transactions, reports and AI saving advice.
 */
public class Student extends User {

    public Student(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    /** Opens the student GUI window. */
    @Override
    public javax.swing.JFrame openDashboard(BudgetApp app) {
        return new StudentFrame(app, this);
    }

    /** The student menu loop. */
    @Override
    public void showMenu(BudgetApp app) {
        BudgetTracker tracker = app.getTracker();
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=============== STUDENT MENU (" + username + ") ===============");
            System.out.println("Balance: " + InputHelper.formatRM(tracker.getBalance(username)));
            System.out.println("1. Record income");
            System.out.println("2. Record expense");
            System.out.println("3. Check balance");
            System.out.println("4. Set monthly budget");
            System.out.println("5. Spending by category");
            System.out.println("6. View / search / delete transactions");
            System.out.println("7. Generate monthly report (saved to file)");
            System.out.println("8. AI Money Coach (tips, budget plan, ask a question)");
            System.out.println("9. Change password");
            System.out.println("10. Savings goals");
            System.out.println("11. Budget history (all months)");
            System.out.println("0. Log out");
            int choice = InputHelper.readInt("Choose: ", 0, 11);
            switch (choice) {
                case 1: recordIncome(app); break;
                case 2: recordExpense(app); break;
                case 3: checkBalance(tracker); break;
                case 4: setBudget(app); break;
                case 5: spendingByCategory(tracker); break;
                case 6: manageTransactions(app); break;
                case 7: generateReport(app); break;
                case 8: aiCoachMenu(app); break;
                case 9: changePassword(app); break;
                case 10: goalsMenu(app); break;
                case 11: budgetHistory(tracker); break;
                case 0: running = false; break;
            }
        }
    }

    /** Records an income such as allowance or part-time pay. */
    private void recordIncome(BudgetApp app) {
        System.out.println("\n-- Record Income --");
        for (int i = 0; i < Income.SOURCES.length; i++) {
            System.out.println("  " + (i + 1) + ". " + Income.SOURCES[i]);
        }
        int s = InputHelper.readInt("Source: ", 1, Income.SOURCES.length);
        double amount = InputHelper.readAmount("Amount (RM): ");
        String date = InputHelper.readDate("Date (YYYY-MM-DD, blank = today): ");
        String note = InputHelper.readOptionalText("Note (optional): ");

        BudgetTracker tracker = app.getTracker();
        Income income = new Income(tracker.generateId(), username, date, amount, Income.SOURCES[s - 1], note);
        tracker.addTransaction(income);
        app.save();
        System.out.println("Saved " + income.getId() + ": +" + InputHelper.formatRM(amount)
                + ". New balance: " + InputHelper.formatRM(tracker.getBalance(username)));
    }

    /** Records an expense and warns the student if the budget is exceeded. */
    private void recordExpense(BudgetApp app) {
        System.out.println("\n-- Record Expense --");
        double amount = InputHelper.readAmount("Amount (RM): ");
        String note = InputHelper.readOptionalText("What was it for? (e.g. Grab to Mid Valley): ");
        String date = InputHelper.readDate("Date (YYYY-MM-DD, blank = today): ");
        String category = chooseCategory(app, note);

        BudgetTracker tracker = app.getTracker();
        Expense expense = new Expense(tracker.generateId(), username, date, amount, category, note);
        tracker.addTransaction(expense);
        app.save();
        System.out.println("Saved " + expense.getId() + ": -" + InputHelper.formatRM(amount)
                + ". New balance: " + InputHelper.formatRM(tracker.getBalance(username)));
        checkBudgetWarning(tracker, expense.getMonth());
    }

    /**
     * Lets the student pick a category, or type 0 to let the AI suggest one from the note.
     * Falls back to the keyword guesser if the AI is unavailable.
     */
    private String chooseCategory(BudgetApp app, String note) {
        for (int i = 0; i < Category.getCount(); i++) {
            System.out.println("  " + (i + 1) + ". " + Category.get(i));
        }
        int choice = InputHelper.readInt("Category (0 = let AI suggest from your note): ", 0, Category.getCount());
        if (choice > 0) {
            return Category.get(choice - 1);
        }
        String suggestion;
        try {
            suggestion = app.getAssistant().suggestCategory(username, note);
            System.out.println("AI suggests: " + suggestion);
        } catch (AIServiceException e) {
            suggestion = AIAssistant.guessCategory(note);
            System.out.println("[!] AI unavailable (" + e.getMessage() + "). Keyword guess: " + suggestion);
        }
        if (InputHelper.readYesNo("Use " + suggestion + "?")) {
            return suggestion;
        }
        return Category.choose();
    }

    /** AI Money Coach sub-menu with the three chat-style AI features. */
    private void aiCoachMenu(BudgetApp app) {
        if (app.getTracker().getTransactionsFor(username, InputHelper.currentMonth()).length == 0) {
            System.out.println("Record some income or expenses this month first.");
            return;
        }
        AIAssistant coach = app.getAssistant();
        int choice;
        do {
            System.out.println("\n-- AI Money Coach --");
            System.out.println("1. Saving tips for this month");
            System.out.println("2. Suggest a budget plan");
            System.out.println("3. Ask a money question");
            System.out.println("0. Back");
            choice = InputHelper.readInt("Choose: ", 0, 3);
            if (choice == 0) break;

            String question = choice == 3 ? InputHelper.readText("Your question: ") : null;
            System.out.println("Asking the AI, please wait...");
            try {
                String reply;
                if (choice == 1) {
                    reply = coach.savingTips(username);
                } else if (choice == 2) {
                    reply = coach.budgetPlan(username);
                } else {
                    reply = coach.ask(username, question);
                }
                System.out.println("\n----------- AI Money Coach -----------");
                System.out.println(reply);
                System.out.println("--------------------------------------");
            } catch (AIServiceException e) {
                System.out.println("[!] AI is unavailable right now: " + e.getMessage());
                System.out.println("Here is some offline help instead:");
                if (choice == 1) {
                    System.out.print(coach.offlineSavingTips(username));
                } else if (choice == 2) {
                    System.out.println(coach.offlineBudgetPlan(username));
                } else {
                    System.out.println(AIAssistant.offlineAnswer());
                }
            }
        } while (choice != 0);
    }

    /** Savings goals sub-menu: view, create, add money, delete. */
    private void goalsMenu(BudgetApp app) {
        BudgetTracker tracker = app.getTracker();
        int choice;
        do {
            SavingsGoal[] goals = tracker.getGoalsFor(username);
            System.out.println("\n-- Savings Goals --");
            if (goals.length == 0) {
                System.out.println("(no goals yet)");
            }
            for (int i = 0; i < goals.length; i++) {
                System.out.println((i + 1) + ". " + goals[i] + "  " + InputHelper.bar(goals[i].getPercent(), 20));
            }
            System.out.println("1. Create goal   2. Add money to a goal   3. Delete a goal   0. Back");
            choice = InputHelper.readInt("Choose: ", 0, 3);
            switch (choice) {
                case 1:
                    String name = InputHelper.readText("Goal name (e.g. New laptop): ");
                    if (tracker.findGoal(username, name) != null) {
                        System.out.println("You already have a goal with that name.");
                        break;
                    }
                    double target = InputHelper.readAmount("Target amount (RM): ");
                    String deadline = InputHelper.readDate("Deadline (YYYY-MM-DD, blank = today): ");
                    tracker.addGoal(new SavingsGoal(username, name, target, deadline));
                    app.save();
                    System.out.println("Goal created. Good luck!");
                    break;
                case 2:
                case 3:
                    if (goals.length == 0) {
                        System.out.println("Create a goal first.");
                        break;
                    }
                    SavingsGoal g = goals[InputHelper.readInt("Goal number: ", 1, goals.length) - 1];
                    if (choice == 3) {
                        if (InputHelper.readYesNo("Delete goal '" + g.getName() + "'?")) {
                            tracker.deleteGoal(username, g.getName());
                            app.save();
                        }
                        break;
                    }
                    try {
                        g.addSaving(InputHelper.readAmount("Amount to add (RM): "));
                        app.save();
                        System.out.println(g.isComplete() ? "Goal reached! Well done!"
                                : "Saved. " + InputHelper.formatRM(g.getRemaining()) + " to go.");
                    } catch (InvalidAmountException e) {
                        System.out.println("[!] " + e.getMessage());
                    }
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    /** Prints a warning when the month's spending is near or over the budget. */
    private void checkBudgetWarning(BudgetTracker tracker, String month) {
        Budget b = tracker.findBudget(username, month);
        if (b == null) {
            System.out.println("Tip: set a monthly budget (option 4) to get overspending warnings.");
            return;
        }
        double spent = tracker.getTotalExpense(username, month);
        double pct = b.percentUsed(spent);
        if (b.isExceeded(spent)) {
            System.out.println("[!] WARNING: You have EXCEEDED your " + month + " budget of "
                    + InputHelper.formatRM(b.getLimit()) + " by "
                    + InputHelper.formatRM(-b.getRemaining(spent)) + "!");
        } else if (pct >= 80) {
            System.out.printf("[!] Careful: %.0f%% of your budget used. Only %s left this month.%n",
                    pct, InputHelper.formatRM(b.getRemaining(spent)));
        } else {
            System.out.printf("Budget used: %.0f%% (%s left)%n", pct, InputHelper.formatRM(b.getRemaining(spent)));
        }
    }

    /** Shows the overall balance and this month's totals. */
    private void checkBalance(BudgetTracker tracker) {
        String month = InputHelper.currentMonth();
        double income = tracker.getTotalIncome(username, month);
        double expense = tracker.getTotalExpense(username, month);
        ReportGenerator rg = new ReportGenerator(tracker);

        System.out.println("\n-- Balance --");
        System.out.printf("Overall balance  : %12s%n", InputHelper.formatRM(tracker.getBalance(username)));
        System.out.println("This month (" + month + "):");
        System.out.printf("  Income         : %12s%n", InputHelper.formatRM(income));
        System.out.printf("  Expenses       : %12s%n", InputHelper.formatRM(expense));
        System.out.printf("  Net            : %12s%n", InputHelper.formatRM(income - expense));
        System.out.println(rg.budgetStatus(username, month));
    }

    /** Prints every month's budget with what was spent, newest month first. */
    private void budgetHistory(BudgetTracker tracker) {
        System.out.println("\n-- Budget History --");
        Budget[] list = tracker.getBudgetsFor(username);
        if (list.length == 0) {
            System.out.println("No budgets yet. Use option 4 to set one.");
            return;
        }
        System.out.printf("%-9s %12s %12s %12s %6s  %s%n", "Month", "Budget", "Spent", "Left", "Used", "Status");
        int over = 0;
        for (int i = 0; i < list.length; i++) {
            Budget b = list[i];
            double spent = tracker.getTotalExpense(username, b.getMonth());
            String status = b.isExceeded(spent) ? "OVER" : b.percentUsed(spent) >= 80 ? "Careful" : "On track";
            if (b.isExceeded(spent)) {
                over++;
            }
            System.out.printf("%-9s %12s %12s %12s %5.0f%%  %s%n", b.getMonth(),
                    InputHelper.formatRM(b.getLimit()), InputHelper.formatRM(spent),
                    InputHelper.formatRM(b.getRemaining(spent)), b.percentUsed(spent), status);
        }
        System.out.println(list.length + " month(s) with a budget, " + over + " over budget.");
    }

    /** Sets or updates the budget for a month. */
    private void setBudget(BudgetApp app) {
        System.out.println("\n-- Set Monthly Budget --");
        String month = InputHelper.readMonth("Month (YYYY-MM, blank = this month): ");
        Budget existing = app.getTracker().findBudget(username, month);
        if (existing != null) {
            System.out.println("Current budget: " + InputHelper.formatRM(existing.getLimit()));
        }
        double limit = InputHelper.readAmount("Budget limit (RM): ");
        app.getTracker().setBudget(username, month, limit);
        app.save();
        System.out.println("Budget for " + month + " set to " + InputHelper.formatRM(limit) + ".");
        checkBudgetWarning(app.getTracker(), month);
    }

    /** Shows how much was spent in each category for a month. */
    private void spendingByCategory(BudgetTracker tracker) {
        String month = InputHelper.readMonth("Month (YYYY-MM, blank = this month): ");
        ReportGenerator rg = new ReportGenerator(tracker);
        System.out.println("\n-- Spending by category: " + month + " --");
        System.out.print(rg.categoryTable(username, month));
        System.out.println("Total: " + InputHelper.formatRM(tracker.getTotalExpense(username, month)));
    }

    /** Sub-menu to list, search and delete transactions. */
    private void manageTransactions(BudgetApp app) {
        BudgetTracker tracker = app.getTracker();
        boolean running = true;
        while (running) {
            System.out.println("\n-- Transactions --");
            System.out.println("1. View this month");
            System.out.println("2. View all");
            System.out.println("3. Search by keyword");
            System.out.println("4. Delete by ID");
            System.out.println("0. Back");
            int choice = InputHelper.readInt("Choose: ", 0, 4);
            switch (choice) {
                case 1:
                    printList(tracker.getTransactionsFor(username, InputHelper.currentMonth()));
                    break;
                case 2:
                    printList(tracker.getTransactionsFor(username, null));
                    break;
                case 3:
                    printList(tracker.search(username, InputHelper.readText("Keyword: ")));
                    break;
                case 4:
                    String id = InputHelper.readText("Transaction ID to delete (e.g. T0003): ");
                    Transaction t = tracker.findById(id, username);
                    if (t == null) {
                        System.out.println("No transaction with that ID.");
                    } else {
                        System.out.println(t);
                        if (InputHelper.readYesNo("Delete this transaction?")) {
                            tracker.deleteTransaction(id, username);
                            app.save();
                            System.out.println("Deleted.");
                        }
                    }
                    break;
                case 0:
                    running = false;
                    break;
            }
        }
    }

    /** Prints a list of transactions as a table. */
    private void printList(Transaction[] list) {
        if (list.length == 0) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println(Transaction.header());
        for (int i = 0; i < list.length; i++) {
            System.out.println(list[i]);
        }
        System.out.println(list.length + " transaction(s).");
    }

    /** Builds the monthly report, shows it, and saves it to the reports folder. */
    private void generateReport(BudgetApp app) {
        String month = InputHelper.readMonth("Month (YYYY-MM, blank = this month): ");
        String report = new ReportGenerator(app.getTracker()).buildMonthlyReport(username, month);
        System.out.println();
        System.out.print(report);
        String path = "reports/report_" + username + "_" + month + ".txt";
        if (app.getFileManager().writeFile(path, report)) {
            System.out.println("Report saved to " + path);
        }
    }

    /** Lets the student change their password. */
    private void changePassword(BudgetApp app) {
        String current = InputHelper.readLine("Current password: ");
        if (!checkPassword(current)) {
            System.out.println("Wrong password.");
            return;
        }
        String newPass = InputHelper.readLine("New password (at least 4 characters): ");
        if (newPass.length() < 4 || newPass.contains("|")) {
            System.out.println("Password must be at least 4 characters and cannot contain '|'.");
            return;
        }
        setPassword(newPass);
        app.save();
        System.out.println("Password changed.");
    }
}
