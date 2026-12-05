/**
 * User - abstract parent class for everyone who can log in.
 * Student and Admin extend it and override showMenu() to give each role
 * its own menu (polymorphism: BudgetApp calls user.showMenu() without
 * knowing which role the user has).
 */
public abstract class User {

    protected String username;
    protected String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /** "STUDENT" or "ADMIN" */
    public abstract String getRole();

    /** Shows this role's text menu until the user logs out. */
    public abstract void showMenu(BudgetApp app);

    /** Opens this role's GUI window (StudentFrame or AdminFrame). */
    public abstract javax.swing.JFrame openDashboard(BudgetApp app);

    /** Converts this user into one line of users.txt */
    public String toFileString() {
        return username + "|" + password + "|" + getRole();
    }
}
