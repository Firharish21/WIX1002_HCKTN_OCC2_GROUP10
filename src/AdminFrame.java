import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

/**
 * AdminFrame - the admin's window with the same sidebar design.
 * Pages: Overview (system statistics), Users (reset password, delete student),
 * Categories (add expense categories) and AI Log.
 */
public class AdminFrame extends JFrame {

    private static final String[] PAGES = {"overview", "users", "categories", "log"};

    private BudgetApp app;
    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private SidebarPanel sidebar;

    private JLabel studentsValue = Theme.label("", Font.BOLD, 28, Theme.TEXT);
    private JLabel transactionsValue = Theme.label("", Font.BOLD, 28, Theme.TEXT);
    private JLabel spendingValue = Theme.label("", Font.BOLD, 28, Theme.TEXT);
    private JLabel aiValue = Theme.label("", Font.BOLD, 28, Theme.TEXT);
    private UserTableModel userModel;
    private JTable overviewTable;
    private JTable userTable;
    private JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    private JTextField newCategoryField = Theme.field(16);
    private JTextArea logArea = new JTextArea();

    public AdminFrame(BudgetApp app, Admin admin) {
        super(Theme.APP_NAME + " - Admin");
        this.app = app;
        userModel = new UserTableModel(app.getUserManager(), app.getTracker());
        overviewTable = new JTable(userModel);
        userTable = new JTable(userModel);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                app.save();
                System.exit(0);
            }
        });

        sidebar = new SidebarPanel(admin.getUsername(), "Administrator", () -> {
            app.save();
            dispose();
            new LoginFrame(app).setVisible(true);
        });
        sidebar.addItem("Overview", NavIcon.DASHBOARD, () -> showPage(0));
        sidebar.addItem("Users", NavIcon.USERS, () -> showPage(1));
        sidebar.addItem("Categories", NavIcon.TAG, () -> showPage(2));
        sidebar.addItem("AI Log", NavIcon.SPARKLE, () -> showPage(3));

        content.add(buildOverview(), PAGES[0]);
        content.add(buildUsers(), PAGES[1]);
        content.add(buildCategories(), PAGES[2]);
        content.add(buildLog(), PAGES[3]);

        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(content, BorderLayout.CENTER);
        setSize(1180, 760);
        setLocationRelativeTo(null);
        refresh();
    }

    private void showPage(int index) {
        sidebar.setActive(index);
        refresh();
        cards.show(content, PAGES[index]);
    }

    private JPanel page(String title, String subtitle, JComponent body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(26, 30, 26, 30));
        p.add(Theme.pageHeader(title, subtitle), BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private RoundedPanel statCard(String title, JLabel value, int icon, Color color) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label(title, Font.PLAIN, 13, Theme.MUTED), BorderLayout.WEST);
        top.add(new JLabel(new NavIcon(icon, color, 20)), BorderLayout.EAST);
        c.add(top, BorderLayout.NORTH);
        c.add(value, BorderLayout.CENTER);
        return c;
    }

    // ------------------------------------------------------------ pages

    private JPanel buildOverview() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Students", studentsValue, NavIcon.USERS, Theme.PURPLE));
        stats.add(statCard("Transactions", transactionsValue, NavIcon.LIST, Theme.ACCENT));
        stats.add(statCard("Spending tracked", spendingValue, NavIcon.WALLET, Theme.EXPENSE));
        stats.add(statCard("AI replies logged", aiValue, NavIcon.SPARKLE, Theme.PINK));

        Theme.styleTable(overviewTable);
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout());
        tableCard.add(Theme.cardTitle("All accounts"), BorderLayout.NORTH);
        tableCard.add(Theme.scroll(overviewTable), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        return page("Admin Overview", "How " + Theme.APP_NAME + " is being used.", body);
    }

    private JPanel buildUsers() {
        Theme.styleTable(userTable);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ModernButton reset = ModernButton.ghost("Reset password", Theme.PURPLE);
        ModernButton delete = ModernButton.ghost("Delete student & data", Theme.EXPENSE);
        reset.addActionListener(e -> resetPassword());
        delete.addActionListener(e -> deleteStudent());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(reset);
        actions.add(delete);

        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 14));
        c.add(actions, BorderLayout.NORTH);
        c.add(Theme.scroll(userTable), BorderLayout.CENTER);
        c.add(Theme.label("Select a student, then choose an action. Admin accounts cannot be changed here.",
                Font.PLAIN, 12, Theme.MUTED), BorderLayout.SOUTH);
        return page("Users", "Manage student accounts.", c);
    }

    private JPanel buildCategories() {
        chips.setOpaque(false);
        ModernButton add = new ModernButton("Add category", Theme.PURPLE);
        add.addActionListener(e -> addCategory());
        newCategoryField.addActionListener(e -> addCategory());
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        addRow.setOpaque(false);
        addRow.add(Theme.label("New category", Font.BOLD, 12, Theme.TEXT));
        addRow.add(newCategoryField);
        addRow.add(add);

        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 16));
        c.add(Theme.cardTitle("Expense categories students can choose"), BorderLayout.NORTH);
        c.add(chips, BorderLayout.CENTER);
        c.add(addRow, BorderLayout.SOUTH);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(c, BorderLayout.NORTH);
        return page("Categories", "Categories are shared by every student and saved in categories.txt.", wrap);
    }

    private JPanel buildLog() {
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setForeground(Theme.TEXT);
        ModernButton refreshButton = ModernButton.ghost("Refresh", Theme.PURPLE);
        refreshButton.addActionListener(e -> refresh());
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 12));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.cardTitle("ai_log.txt"), BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);
        c.add(top, BorderLayout.NORTH);
        c.add(Theme.scroll(logArea), BorderLayout.CENTER);
        return page("AI Log", "Every AI reply shown to a student is recorded here.", c);
    }

    // ------------------------------------------------------------ actions

    /** Updates the statistics, tables, category chips and log. */
    private void refresh() {
        UserManager um = app.getUserManager();
        BudgetTracker tracker = app.getTracker();
        int students = 0;
        double spending = 0;
        for (int i = 0; i < um.getUserCount(); i++) {
            User u = um.getUser(i);
            if (u instanceof Student) {
                students++;
                spending += tracker.getTotalExpense(u.getUsername(), null);
            }
        }
        studentsValue.setText(String.valueOf(students));
        transactionsValue.setText(String.valueOf(tracker.getTransactionCount()));
        spendingValue.setText(InputHelper.formatRM(spending));

        String log = app.getFileManager().readFile("ai_log.txt");
        int replies = 0;
        if (log != null) {
            int index = log.indexOf("] user=");
            while (index != -1) {   // count entries with indexOf in a loop
                replies++;
                index = log.indexOf("] user=", index + 1);
            }
        }
        aiValue.setText(String.valueOf(replies));
        logArea.setText(log == null || log.isEmpty() ? "No AI replies yet." : log);

        chips.removeAll();
        for (int i = 0; i < Category.getCount(); i++) {
            RoundedPanel chip = new RoundedPanel(new BorderLayout(), Theme.CHART[i % Theme.CHART.length], null);
            chip.setShadow(false);
            chip.setRadius(18);
            chip.setBorder(new EmptyBorder(8, 16, 8, 16));
            chip.add(Theme.label(Category.get(i), Font.BOLD, 13, Color.WHITE));
            chips.add(chip);
        }
        chips.setPreferredSize(new Dimension(600, 120));
        chips.revalidate();
        chips.repaint();
        userModel.refresh();
    }

    private User selectedStudent() {
        int r = userTable.getSelectedRow();
        if (r == -1) {
            Theme.error(this, "Select a user in the table first.");
            return null;
        }
        User u = userModel.getRow(r);
        if (!(u instanceof Student)) {
            Theme.error(this, "This option only works on student accounts.");
            return null;
        }
        return u;
    }

    private void resetPassword() {
        User u = selectedStudent();
        if (u == null) return;
        String p = JOptionPane.showInputDialog(this, "New password for " + u.getUsername() + ":");
        if (p == null) return;
        if (p.length() < 4 || p.contains("|")) {
            Theme.error(this, "Password must be at least 4 characters and cannot contain '|'.");
            return;
        }
        u.setPassword(p);
        app.save();
        Toast.show(this, "Password reset for " + u.getUsername(), Theme.PURPLE);
    }

    private void deleteStudent() {
        User u = selectedStudent();
        if (u == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + u.getUsername()
                + " and ALL their transactions, budgets and goals?\nThis cannot be undone.",
                "Delete student", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            int removed = app.getTracker().deleteAllForUser(u.getUsername());
            app.getUserManager().removeUser(u.getUsername());
            app.save();
            refresh();
            Toast.show(this, "Deleted " + u.getUsername() + " (" + removed + " transactions)", Theme.EXPENSE);
        }
    }

    private void addCategory() {
        String name = newCategoryField.getText().trim().replace("|", "/");
        if (name.isEmpty()) {
            Theme.error(this, "Type a category name first.");
            return;
        }
        if (Category.add(name)) {
            app.save();
            newCategoryField.setText("");
            refresh();
            Toast.show(this, "Category '" + name + "' added", Theme.PURPLE);
        } else {
            Theme.error(this, "That category already exists or the list is full.");
        }
    }
}
