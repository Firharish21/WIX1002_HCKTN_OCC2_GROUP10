/**
 * Income - money the student receives, e.g. allowance or part-time pay.
 * Overrides the abstract methods of Transaction so its amount is positive.
 */
public class Income extends Transaction {

    /** Fixed list of income sources shown in the menu. */
    public static final String[] SOURCES = {"Allowance", "Part-time Job", "Scholarship/PTPTN", "Others"};

    private String source;

    public Income(String id, String username, String date, double amount, String source, String description) {
        super(id, username, date, amount, description);
        this.source = source;
    }

    @Override
    public String getType() {
        return "INCOME";
    }

    @Override
    public String getLabel() {
        return source;
    }

    /** Income adds to the balance. */
    @Override
    public double getSignedAmount() {
        return amount;
    }
}
