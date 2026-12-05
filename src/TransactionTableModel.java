import javax.swing.table.AbstractTableModel;

/**
 * TransactionTableModel - lets a JTable show a plain Transaction[] array.
 * The table reads directly from the array, so no Java collection is used.
 */
public class TransactionTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Date", "Type", "Source / Category", "Amount (RM)", "Note"};

    private Transaction[] rows = new Transaction[0];

    /** Replaces the rows shown in the table. */
    public void setRows(Transaction[] rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    /** Returns the transaction in a table row. */
    public Transaction getRow(int index) {
        return rows[index];
    }

    @Override
    public int getRowCount() {
        return rows.length;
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
        Transaction t = rows[row];
        switch (column) {
            case 0: return t.getId();
            case 1: return t.getDate();
            case 2: return t.getType();
            case 3: return t.getLabel();
            case 4: return String.format("%+.2f", t.getSignedAmount());
            default: return t.getDescription();
        }
    }
}
