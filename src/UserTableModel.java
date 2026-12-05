import javax.swing.table.AbstractTableModel;

/**
 * UserTableModel - lets the admin's JTable show every user straight from
 * the UserManager's User[] array, with each user's transaction count and balance.
 */
public class UserTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"Username", "Role", "Transactions", "Balance"};

    private UserManager users;
    private BudgetTracker tracker;

    public UserTableModel(UserManager users, BudgetTracker tracker) {
        this.users = users;
        this.tracker = tracker;
    }

    /** Returns the user in a table row. */
    public User getRow(int index) {
        return users.getUser(index);
    }

    /** Call after users change so the table redraws. */
    public void refresh() {
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return users.getUserCount();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        User u = users.getUser(row);
        switch (column) {
            case 0: return u.getUsername();
            case 1: return u.getRole();
            case 2: return tracker.countTransactionsFor(u.getUsername());
            default: return InputHelper.formatRM(tracker.getBalance(u.getUsername()));
        }
    }
}
