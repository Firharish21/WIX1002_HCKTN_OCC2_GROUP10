/**
 * Expense - money the student spends in a category such as Food or Transport.
 * Overrides the abstract methods of Transaction so its amount is negative.
 */
public class Expense extends Transaction {

    private String category;

    public Expense(String id, String username, String date, double amount, String category, String description) {
        super(id, username, date, amount, description);
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }

    @Override
    public String getLabel() {
        return category;
    }

    /** Expenses reduce the balance. */
    @Override
    public double getSignedAmount() {
        return -amount;
    }
}
