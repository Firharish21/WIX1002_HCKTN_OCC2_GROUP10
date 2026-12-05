/**
 * SavingsGoal - something a student is saving towards, e.g. "New laptop, RM3000 by 2027-06-30".
 * The student adds money to the goal over time and the app shows the progress.
 */
public class SavingsGoal {

    private String username;
    private String name;
    private double target;
    private double saved;
    private String deadline;   // YYYY-MM-DD

    /** Creates a new goal with nothing saved yet (constructor overloading). */
    public SavingsGoal(String username, String name, double target, String deadline) {
        this(username, name, target, 0, deadline);
    }

    /** Creates a goal with an amount already saved (used when loading from file). */
    public SavingsGoal(String username, String name, double target, double saved, String deadline) {
        this.username = username;
        this.name = name.replace("|", "/");
        this.target = target;
        this.saved = saved;
        this.deadline = deadline;
    }

    public String getUsername() { return username; }
    public String getName() { return name; }
    public double getTarget() { return target; }
    public double getSaved() { return saved; }
    public String getDeadline() { return deadline; }

    /**
     * Adds money to the goal.
     * @throws InvalidAmountException if the amount is not positive or is more than what is still needed
     */
    public void addSaving(double amount) throws InvalidAmountException {
        InputHelper.validateAmount(amount);
        if (amount > getRemaining() + 0.001) {
            throw new InvalidAmountException("Only " + InputHelper.formatRM(getRemaining())
                    + " more is needed to reach this goal.");
        }
        saved += amount;
    }

    /** Money still needed to reach the target. */
    public double getRemaining() {
        return Math.max(0, target - saved);
    }

    /** Progress in percent (0-100). */
    public double getPercent() {
        return Math.min(100, saved / target * 100);
    }

    public boolean isComplete() {
        return saved >= target - 0.001;
    }

    /** Converts this goal into one line of goals.txt */
    public String toFileString() {
        return username + "|" + name + "|" + String.format("%.2f", target) + "|"
                + String.format("%.2f", saved) + "|" + deadline;
    }

    @Override
    public String toString() {
        return String.format("%-20s %10s / %-10s %5.1f%%  due %s%s", name, InputHelper.formatRM(saved),
                InputHelper.formatRM(target), getPercent(), deadline, isComplete() ? "  (DONE!)" : "");
    }
}
