/**
 * Transaction - abstract parent class for every money movement.
 * Income and Expense extend this class and override the abstract methods,
 * so the program can treat both types the same way (polymorphism),
 * e.g. the balance is just the sum of getSignedAmount() of all transactions.
 */
public abstract class Transaction {

    protected String id;
    protected String username;
    protected String date;        // YYYY-MM-DD
    protected double amount;      // always stored as a positive number
    protected String description;

    public Transaction(String id, String username, String date, double amount, String description) {
        this.id = id;
        this.username = username;
        this.date = date;
        this.amount = amount;
        this.description = description.replace("|", "/");
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getDate() { return date; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }

    /** Returns the month part of the date, e.g. 2026-12 */
    public String getMonth() {
        return date.substring(0, 7);
    }

    /** "INCOME" or "EXPENSE" - used in the file and on screen. */
    public abstract String getType();

    /** The income source or the expense category. */
    public abstract String getLabel();

    /** Positive for income, negative for expense. */
    public abstract double getSignedAmount();

    /** Converts this transaction into one line of transactions.txt */
    public String toFileString() {
        return getType() + "|" + id + "|" + username + "|" + date + "|"
                + String.format("%.2f", amount) + "|" + getLabel() + "|" + description;
    }

    /** One formatted row for tables on screen and in reports. */
    @Override
    public String toString() {
        String money = String.format("%+.2f", getSignedAmount());
        return String.format("%-6s %-10s %-8s %-18s %10s  %s",
                id, date, getType(), getLabel(), money, description);
    }

    /** Column headings matching toString(). */
    public static String header() {
        return String.format("%-6s %-10s %-8s %-18s %10s  %s",
                "ID", "Date", "Type", "Source/Category", "Amount(RM)", "Note");
    }
}
