/**
 * Budget - the spending limit a student sets for one month.
 */
public class Budget {

    private String username;
    private String month;   // YYYY-MM
    private double limit;

    public Budget(String username, String month, double limit) {
        this.username = username;
        this.month = month;
        this.limit = limit;
    }

    public String getUsername() { return username; }
    public String getMonth() { return month; }
    public double getLimit() { return limit; }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    /** True when the amount spent is more than the limit. */
    public boolean isExceeded(double spent) {
        return spent > limit;
    }

    /** How much of the budget has been used, in percent. */
    public double percentUsed(double spent) {
        return spent / limit * 100;
    }

    /** Money left before the limit is reached (negative when exceeded). */
    public double getRemaining(double spent) {
        return limit - spent;
    }

    /** Converts this budget into one line of budgets.txt */
    public String toFileString() {
        return username + "|" + month + "|" + String.format("%.2f", limit);
    }
}
