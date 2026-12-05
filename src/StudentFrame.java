import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/**
 * StudentFrame - the student's main window: a dark sidebar on the left and
 * six pages on the right (Dashboard, Transactions, Add, Budget & Goals,
 * Reports, AI Coach). Every action calls the same backend classes as the
 * text menu, and every change is saved to the text files straight away.
 */
public class StudentFrame extends JFrame {

    private BudgetApp app;
    private BudgetTracker tracker;
    private ReportGenerator reports;
    private AIAssistant assistant;
    private String username;

    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private SidebarPanel sidebar;
    private static final String[] PAGES = {"dashboard", "transactions", "add", "budget", "reports", "ai"};

    // dashboard
    private JLabel heroBalance = Theme.label("", Font.BOLD, 36, Color.WHITE);
    private JLabel heroIncome = Theme.label("", Font.BOLD, 15, Color.WHITE);
    private JLabel heroExpense = Theme.label("", Font.BOLD, 15, Color.WHITE);
    private JLabel heroNet = Theme.label("", Font.BOLD, 15, Color.WHITE);
    private ProgressRing dashRing = new ProgressRing(118);
    private JLabel dashBudgetText = Theme.label("", Font.PLAIN, 12, Theme.MUTED);
    private JLabel tipLabel = new JLabel();
    private SenMascot mascot = new SenMascot(74);
    private JLabel moodLabel = new JLabel();
    private javax.swing.Timer countUp;   // animates the balance when the dashboard opens
    private double shownBalance = 0;
    private DonutChartPanel donut;
    private TrendChartPanel trend;
    private JPanel recentList = verticalPanel();
    private JPanel goalsMini = verticalPanel();

    // transactions
    private TransactionTableModel tableModel = new TransactionTableModel();
    private JTable table = new JTable(tableModel);
    private JTextField searchField = Theme.field(14);
    private JTextField monthFilter = Theme.field(7);
    private JComboBox<String> typeFilter = new JComboBox<>(new String[] {"All types", "Income", "Expense"});
    private JLabel tableSummary = Theme.label(" ", Font.PLAIN, 13, Theme.MUTED);

    // add transaction
    private boolean incomeMode = false;
    private ModernButton expenseToggle = new ModernButton("Expense", Theme.EXPENSE);
    private ModernButton incomeToggle = ModernButton.ghost("Income", Theme.INCOME);
    private JTextField amountField = Theme.field(10);
    private JTextField noteField = Theme.field(20);
    private JTextField dateField = Theme.field(10);
    private JLabel labelTitle = Theme.label("Category", Font.BOLD, 12, Theme.TEXT);
    private JComboBox<String> labelBox = new JComboBox<>();
    private ModernButton suggestButton = ModernButton.ghost("AI suggest", Theme.PURPLE)
            .withIcon(new NavIcon(NavIcon.SPARKLE, Theme.PURPLE, 15));
    private JLabel suggestStatus = Theme.label(" ", Font.PLAIN, 12, Theme.MUTED);
    private JPanel addRecentList = verticalPanel();

    // budget & goals
    private JTextField budgetMonthField = Theme.field(7);
    private JTextField budgetAmountField = Theme.field(8);
    private ProgressRing budgetRing = new ProgressRing(150);
    private JLabel budgetInfo = new JLabel();
    private JPanel budgetHistoryList = verticalPanel();
    private CategoryChartPanel categoryBars;
    private JPanel goalsList = scrollableVertical();
    private JTextField goalNameField = Theme.field(12);
    private JTextField goalTargetField = Theme.field(7);
    private JTextField goalDeadlineField = Theme.field(9);

    // reports
    private JTextField reportMonthField = Theme.field(7);
    private JTextArea reportArea = new JTextArea();
    private JLabel reportSaved = Theme.label(" ", Font.PLAIN, 13, Theme.INCOME);

    // AI coach
    private JPanel chatPanel = verticalPanel();
    private JScrollPane chatScroll;
    private JTextField chatInput = Theme.field(30);
    private ModernButton[] aiButtons = new ModernButton[6];
    private int aiButtonCount = 0;

    public StudentFrame(BudgetApp app, Student student) {
        super(Theme.APP_NAME + " - " + student.getUsername());
        this.app = app;
        this.tracker = app.getTracker();
        this.reports = new ReportGenerator(tracker);
        this.assistant = app.getAssistant();
        this.username = student.getUsername();
        donut = new DonutChartPanel(tracker, username);
        trend = new TrendChartPanel(tracker, username);
        categoryBars = new CategoryChartPanel(tracker, username);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                app.save();
                System.exit(0);
            }
        });

        sidebar = new SidebarPanel(username, "Student", this::logout);
        sidebar.addItem("Dashboard", NavIcon.DASHBOARD, () -> showPage(0));
        sidebar.addItem("Transactions", NavIcon.LIST, () -> showPage(1));
        sidebar.addItem("Add Transaction", NavIcon.PLUS, () -> showPage(2));
        sidebar.addItem("Budget & Goals", NavIcon.TARGET, () -> showPage(3));
        sidebar.addItem("Reports", NavIcon.REPORT, () -> showPage(4));
        sidebar.addItem("AI Coach", NavIcon.SPARKLE, () -> showPage(5));

        content.setBackground(Theme.BG);
        content.add(buildDashboard(), PAGES[0]);
        content.add(buildTransactions(), PAGES[1]);
        content.add(buildAddPage(), PAGES[2]);
        content.add(buildBudgetPage(), PAGES[3]);
        content.add(buildReportsPage(), PAGES[4]);
        content.add(buildAIPage(), PAGES[5]);

        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(content, BorderLayout.CENTER);
        setSize(1280, 830);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        refreshAll();
    }

    /** Shows a page by index and refreshes its numbers. */
    public void showPage(int index) {
        sidebar.setActive(index);
        refreshAll();
        cards.show(content, PAGES[index]);
    }

    // =================================================================== layout helpers

    /** A vertical panel that fits the width of the scroll pane it sits in. */
    private static JPanel scrollableVertical() {
        JPanel p = new ScrollablePanel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static JPanel verticalPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    /** A page: padded background with a title on top. */
    private JPanel page(String title, String subtitle, JComponent body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(26, 30, 26, 30));
        p.add(Theme.pageHeader(title, subtitle), BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    /** A white card with a title. */
    private RoundedPanel card(String title, JComponent body) {
        RoundedPanel c = new RoundedPanel(new BorderLayout());
        if (title != null) {
            c.add(Theme.cardTitle(title), BorderLayout.NORTH);
        }
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    private static GridBagConstraints at(int x, int y, int w, double wx, double wy) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = w;
        c.weightx = wx;
        c.weighty = wy;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 16, 16);
        return c;
    }

    /** A label above a component, for forms. */
    private static JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(Theme.label(label, Font.BOLD, 12, Theme.TEXT), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private static JPanel row(int gap, Component... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            p.add(parts[i]);
        }
        return p;
    }

    // =================================================================== dashboard

    private JPanel buildDashboard() {
        JPanel grid = new ScrollablePanel(new GridBagLayout());
        grid.setOpaque(false);

        // hero balance card with gradient
        RoundedPanel hero = new RoundedPanel(new BorderLayout(0, 14), Theme.PURPLE, Theme.PINK);
        hero.setDecorated(true);
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));
        JPanel heroTop = new JPanel(new BorderLayout(0, 4));
        heroTop.setOpaque(false);
        heroTop.add(Theme.label("Total balance", Font.PLAIN, 14, new Color(230, 230, 255)), BorderLayout.NORTH);
        heroTop.add(heroBalance, BorderLayout.CENTER);
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(heroStat("Income this month", heroIncome));
        stats.add(heroStat("Spent this month", heroExpense));
        stats.add(heroStat("Net this month", heroNet));
        hero.add(heroTop, BorderLayout.NORTH);
        hero.add(stats, BorderLayout.SOUTH);
        grid.add(hero, at(0, 0, 2, 2, 0));

        // budget ring card
        JPanel ringBody = new JPanel(new BorderLayout(0, 8));
        ringBody.setOpaque(false);
        JPanel ringWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        ringWrap.setOpaque(false);
        ringWrap.add(dashRing);
        ringBody.add(ringWrap, BorderLayout.CENTER);
        dashBudgetText.setHorizontalAlignment(JLabel.CENTER);
        ringBody.add(dashBudgetText, BorderLayout.SOUTH);
        grid.add(card("Monthly budget", ringBody), at(2, 0, 1, 1, 0));

        // "Sen says" card: the mascot reacts to the budget, plus the tip of the day
        JPanel senTop = new JPanel(new BorderLayout(10, 0));
        senTop.setOpaque(false);
        senTop.add(mascot, BorderLayout.WEST);
        moodLabel.setFont(Theme.font(Font.BOLD, 13));
        moodLabel.setForeground(Theme.TEXT);
        senTop.add(moodLabel, BorderLayout.CENTER);
        JPanel tipBody = new JPanel(new BorderLayout(0, 10));
        tipBody.setOpaque(false);
        tipLabel.setFont(Theme.font(Font.PLAIN, 12));
        tipLabel.setForeground(Theme.MUTED);
        tipLabel.setVerticalAlignment(JLabel.TOP);
        setTip(AIAssistant.tipOfTheDay());
        ModernButton coach = ModernButton.ghost("Ask the AI coach", Theme.PURPLE)
                .withIcon(new NavIcon(NavIcon.SPARKLE, Theme.PURPLE, 14));
        coach.addActionListener(e -> showPage(5));
        tipBody.add(senTop, BorderLayout.NORTH);
        tipBody.add(tipLabel, BorderLayout.CENTER);
        tipBody.add(coach, BorderLayout.SOUTH);
        RoundedPanel tipCard = card("Sen says", tipBody);
        tipCard.setCardColor(Theme.SOFT_GOLD);
        GridBagConstraints tc = at(3, 0, 1, 1, 0);
        tc.insets = new Insets(0, 0, 16, 0);
        grid.add(tipCard, tc);

        // charts
        grid.add(card("Where your money went this month", donut), at(0, 1, 2, 2, 1));
        GridBagConstraints trendC = at(2, 1, 2, 2, 1);
        trendC.insets = new Insets(0, 0, 16, 0);
        grid.add(card("Last 6 months", trend), trendC);

        // recent + goals
        grid.add(card("Recent transactions", recentList), at(0, 2, 2, 2, 0.6));
        GridBagConstraints gc = at(2, 2, 2, 2, 0.6);
        gc.insets = new Insets(0, 0, 0, 0);
        grid.add(card("Savings goals", goalsMini), gc);

        // scroll when the window is shorter than the dashboard, so charts keep their size
        JScrollPane dashScroll = new JScrollPane(grid);
        dashScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        dashScroll.getViewport().setBackground(Theme.BG);
        dashScroll.getVerticalScrollBar().setUnitIncrement(16);
        return page(greeting() + ", " + username, "Here's your money at a glance. Every sen counts.", dashScroll);
    }

    /** "Good morning", "Good afternoon" or "Good evening", from the clock. */
    private static String greeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }

    /** Counts the hero balance up from its last value to the new one in about half a second. */
    private void animateBalance(double target) {
        if (countUp != null) countUp.stop();
        double start = shownBalance;
        int steps = 18;
        int[] step = {0};
        countUp = new javax.swing.Timer(28, e -> {
            step[0]++;
            double t = step[0] / (double) steps;
            double eased = 1 - Math.pow(1 - t, 3);
            heroBalance.setText(InputHelper.formatRM(start + (target - start) * eased));
            if (step[0] >= steps) {
                ((javax.swing.Timer) e.getSource()).stop();
                heroBalance.setText(InputHelper.formatRM(target));
            }
        });
        shownBalance = target;
        heroBalance.setText(InputHelper.formatRM(start));
        countUp.start();
    }

    /** One of the three small translucent stat boxes inside the hero card. */
    private JPanel heroStat(String title, JLabel value) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 2), new Color(255, 255, 255, 38), null);
        p.setShadow(false);
        p.setRadius(14);
        p.setBorder(new EmptyBorder(10, 14, 10, 14));
        p.add(Theme.label(title, Font.PLAIN, 12, new Color(230, 230, 255)), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void setTip(String tip) {
        tipLabel.setText("<html><body style='width:170px'><b>Tip:</b> " + tip + "</body></html>");
    }

    /** A row for lists of transactions: coloured dot, label, note/date, amount. */
    private JPanel transactionRow(Transaction t) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        Color color = t instanceof Income ? Theme.INCOME : Theme.categoryColor(t.getLabel());
        row.add(new Dot(color, t.getLabel().substring(0, 1)), BorderLayout.WEST);

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(Theme.label(t.getLabel(), Font.BOLD, 13, Theme.TEXT), BorderLayout.NORTH);
        String note = t.getDescription().equals("-") ? "" : t.getDescription() + "  ·  ";
        text.add(Theme.label(note + t.getDate(), Font.PLAIN, 12, Theme.MUTED), BorderLayout.SOUTH);
        row.add(text, BorderLayout.CENTER);

        row.add(Theme.label(InputHelper.formatRM(t.getSignedAmount(), true), Font.BOLD, 14,
                t instanceof Income ? Theme.INCOME : Theme.EXPENSE), BorderLayout.EAST);
        return row;
    }

    /** Fills a list panel with the newest transactions. */
    private void fillRecent(JPanel list, int count) {
        list.removeAll();
        Transaction[] recent = tracker.getRecentTransactions(username, count);
        if (recent.length == 0) {
            list.add(Theme.label("No transactions yet. Add your first one!", Font.PLAIN, 13, Theme.MUTED));
        }
        for (int i = 0; i < recent.length; i++) {
            list.add(transactionRow(recent[i]));
        }
        list.revalidate();
        list.repaint();
    }

    /** Small summary of goals on the dashboard. */
    private void fillGoalsMini() {
        goalsMini.removeAll();
        SavingsGoal[] goals = tracker.getGoalsFor(username);
        if (goals.length == 0) {
            goalsMini.add(Theme.label("No goals yet.", Font.PLAIN, 13, Theme.MUTED));
            goalsMini.add(Box.createVerticalStrut(10));
            ModernButton create = ModernButton.ghost("Create a savings goal", Theme.ACCENT);
            create.addActionListener(e -> showPage(3));
            goalsMini.add(create);
        }
        for (int i = 0; i < goals.length && i < 3; i++) {
            goalsMini.add(goalProgress(goals[i]));
            goalsMini.add(Box.createVerticalStrut(12));
        }
        goalsMini.revalidate();
        goalsMini.repaint();
    }

    /** Goal name, amount and a progress bar. */
    private JPanel goalProgress(SavingsGoal g) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label(g.getName() + (g.isComplete() ? "  - reached!" : ""), Font.BOLD, 13, Theme.TEXT), BorderLayout.WEST);
        top.add(Theme.label(InputHelper.formatRM(g.getSaved()) + " / " + InputHelper.formatRM(g.getTarget()),
                Font.PLAIN, 12, Theme.MUTED), BorderLayout.EAST);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) g.getPercent());
        bar.setForeground(g.isComplete() ? Theme.INCOME : Theme.PURPLE);
        bar.setBackground(Theme.BORDER);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 8));
        p.add(top, BorderLayout.NORTH);
        p.add(bar, BorderLayout.SOUTH);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    // =================================================================== transactions

    private JPanel buildTransactions() {
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(260);
        Theme.styleCombo(typeFilter);

        ModernButton apply = new ModernButton("Apply", Theme.PURPLE);
        ModernButton clear = ModernButton.ghost("Clear", Theme.PURPLE);
        ModernButton delete = ModernButton.ghost("Delete selected", Theme.EXPENSE);
        apply.addActionListener(e -> loadTable());
        searchField.addActionListener(e -> loadTable());
        clear.addActionListener(e -> {
            searchField.setText("");
            monthFilter.setText("");
            typeFilter.setSelectedIndex(0);
            loadTable();
        });
        delete.addActionListener(e -> deleteSelected());

        JPanel filters = new JPanel(new BorderLayout());
        filters.setOpaque(false);
        filters.add(row(10, Theme.label("Search", Font.BOLD, 12, Theme.TEXT), searchField,
                Theme.label("Month", Font.BOLD, 12, Theme.TEXT), monthFilter, typeFilter, apply, clear), BorderLayout.WEST);
        filters.add(delete, BorderLayout.EAST);
        monthFilter.setToolTipText("YYYY-MM, e.g. 2026-12. Leave blank for all months.");

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 12));
        tableCard.add(filters, BorderLayout.NORTH);
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);
        tableCard.add(tableSummary, BorderLayout.SOUTH);
        return page("Transactions", "Search, filter and manage everything you've recorded.", tableCard);
    }

    /** Fills the table from the search box, month filter and type filter. */
    private void loadTable() {
        String keyword = searchField.getText().trim();
        String month = monthFilter.getText().trim();
        Transaction[] rows;
        if (!keyword.isEmpty()) {
            rows = tracker.search(username, keyword);
        } else if (month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            rows = tracker.getTransactionsFor(username, month);
        } else {
            rows = tracker.getTransactionsFor(username, null);
        }

        // keep only the chosen type (loop + new array, no collections)
        int type = typeFilter.getSelectedIndex();
        int count = 0;
        for (int i = 0; i < rows.length; i++) {
            if (type == 0 || (type == 1 && rows[i] instanceof Income) || (type == 2 && rows[i] instanceof Expense)) {
                count++;
            }
        }
        Transaction[] shown = new Transaction[count];
        double in = 0;
        double out = 0;
        int k = 0;
        for (int i = 0; i < rows.length; i++) {
            if (type == 0 || (type == 1 && rows[i] instanceof Income) || (type == 2 && rows[i] instanceof Expense)) {
                shown[k++] = rows[i];
                if (rows[i] instanceof Income) in += rows[i].getAmount();
                else out += rows[i].getAmount();
            }
        }
        tableModel.setRows(shown);
        tableSummary.setText(count + " transaction(s)   ·   In " + InputHelper.formatRM(in, true)
                + "   ·   Out " + InputHelper.formatRM(-out, true));
    }

    /** Deletes the selected transaction after confirmation. */
    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r == -1) {
            Theme.error(this, "Select a transaction in the table first.");
            return;
        }
        Transaction t = tableModel.getRow(r);
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + t.getId() + " (" + t.getLabel() + ", "
                + InputHelper.formatRM(t.getAmount()) + ")?", "Delete transaction", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            tracker.deleteTransaction(t.getId(), username);
            app.save();
            refreshAll();
            Toast.show(this, "Deleted " + t.getId(), Theme.EXPENSE);
        }
    }

    // =================================================================== add transaction

    private JPanel buildAddPage() {
        Theme.styleCombo(labelBox);
        amountField.setFont(Theme.font(Font.BOLD, 22));
        dateField.setText(InputHelper.today());
        noteField.setToolTipText("e.g. Grab to Mid Valley, nasi lemak, Shopee order");

        expenseToggle.addActionListener(e -> setIncomeMode(false));
        incomeToggle.addActionListener(e -> setIncomeMode(true));
        suggestButton.addActionListener(e -> suggestCategory());

        JPanel toggle = new JPanel(new GridLayout(1, 2, 8, 0));
        toggle.setOpaque(false);
        toggle.add(expenseToggle);
        toggle.add(incomeToggle);

        JPanel categoryRow = new JPanel(new BorderLayout(8, 0));
        categoryRow.setOpaque(false);
        categoryRow.add(labelBox, BorderLayout.CENTER);
        categoryRow.add(suggestButton, BorderLayout.EAST);
        JPanel categoryBlock = new JPanel(new BorderLayout(0, 6));
        categoryBlock.setOpaque(false);
        categoryBlock.add(labelTitle, BorderLayout.NORTH);
        categoryBlock.add(categoryRow, BorderLayout.CENTER);
        categoryBlock.add(suggestStatus, BorderLayout.SOUTH);

        ModernButton save = new ModernButton("Save transaction", Theme.PURPLE);
        save.addActionListener(e -> saveTransaction());

        // stack the rows at their natural height (GridBag, no vertical stretching)
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        JComponent[] rows = {toggle, labeled("Amount (RM)", amountField), labeled("What was it for?", noteField),
            categoryBlock, labeled("Date (YYYY-MM-DD)", dateField), save};
        for (int i = 0; i < rows.length; i++) {
            GridBagConstraints rc = new GridBagConstraints();
            rc.gridx = 0;
            rc.gridy = i;
            rc.weightx = 1;
            rc.fill = GridBagConstraints.HORIZONTAL;
            rc.insets = new Insets(i == rows.length - 1 ? 10 : 0, 0, 16, 0);
            form.add(rows[i], rc);
        }
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = rows.length;
        filler.weighty = 1;
        form.add(Box.createVerticalGlue(), filler);
        toggle.setPreferredSize(new Dimension(100, 44));
        save.setPreferredSize(new Dimension(100, 48));
        setIncomeMode(false);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints left = at(0, 0, 1, 1.3, 1);
        grid.add(card("New transaction", form), left);

        JPanel side = new JPanel(new GridBagLayout());
        side.setOpaque(false);
        JPanel features = verticalPanel();
        features.add(featureLine(NavIcon.SPARKLE, Theme.PURPLE, "AI auto-category",
                "Type what you bought, click AI suggest."));
        features.add(Box.createVerticalStrut(12));
        features.add(featureLine(NavIcon.TARGET, Theme.WARNING, "Budget alerts",
                "Warned at 80% and when you go over."));
        features.add(Box.createVerticalStrut(12));
        features.add(featureLine(NavIcon.WALLET, Theme.ACCENT, "Saved instantly",
                "Stored in text files, reloaded next time."));
        GridBagConstraints s1 = at(0, 0, 1, 1, 0);
        s1.insets = new Insets(0, 0, 16, 0);
        side.add(card("Smart features", features), s1);
        GridBagConstraints s2 = at(0, 1, 1, 1, 1);
        s2.insets = new Insets(0, 0, 0, 0);
        side.add(card("Recently added", addRecentList), s2);
        GridBagConstraints right = at(1, 0, 1, 1, 1);
        right.insets = new Insets(0, 0, 0, 0);
        grid.add(side, right);

        return page("Add Transaction", "Record money in or out. Takes 5 seconds.", grid);
    }

    /** An icon with a bold title and a muted description. */
    private JPanel featureLine(int icon, Color color, String title, String text) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel iconLabel = new JLabel(new NavIcon(icon, color, 20));
        iconLabel.setVerticalAlignment(JLabel.TOP);
        p.add(iconLabel, BorderLayout.WEST);
        JPanel t = new JPanel(new BorderLayout(0, 2));
        t.setOpaque(false);
        t.add(Theme.label(title, Font.BOLD, 13, Theme.TEXT), BorderLayout.NORTH);
        t.add(Theme.label(text, Font.PLAIN, 12, Theme.MUTED), BorderLayout.SOUTH);
        p.add(t, BorderLayout.CENTER);
        return p;
    }

    /** Switches the form between income and expense. */
    private void setIncomeMode(boolean income) {
        incomeMode = income;
        Color lightRed = new Color(235, 87, 87, 28);
        Color lightGreen = new Color(0, 168, 132, 28);
        expenseToggle.setColors(income ? lightRed : Theme.EXPENSE, income ? Theme.EXPENSE : Color.WHITE);
        incomeToggle.setColors(income ? Theme.INCOME : lightGreen, income ? Color.WHITE : Theme.INCOME);
        labelTitle.setText(income ? "Source" : "Category");
        if (income) {
            labelBox.setModel(new DefaultComboBoxModel<>(Income.SOURCES));
        } else {
            String[] names = new String[Category.getCount()];
            for (int i = 0; i < names.length; i++) {
                names[i] = Category.get(i);
            }
            labelBox.setModel(new DefaultComboBoxModel<>(names));
        }
        suggestButton.setVisible(!income);
        suggestStatus.setText(income ? " " : "Tip: type the note above, then let the AI pick the category.");
        suggestStatus.setForeground(Theme.MUTED);
    }

    /** Asks the AI which category the note belongs to (keyword guess if offline). */
    private void suggestCategory() {
        String note = noteField.getText().trim();
        if (note.isEmpty()) {
            Theme.error(this, "Type what the expense was for first, e.g. 'Grab to Mid Valley'.");
            return;
        }
        suggestButton.setEnabled(false);
        suggestStatus.setForeground(Theme.MUTED);
        suggestStatus.setText("Asking the AI...");
        new SwingWorker<String, Void>() {
            private String error = null;

            @Override
            protected String doInBackground() {
                try {
                    return assistant.suggestCategory(username, note);
                } catch (AIServiceException e) {
                    error = e.getMessage();
                    return AIAssistant.guessCategory(note);
                }
            }

            @Override
            protected void done() {
                try {
                    String category = get();
                    labelBox.setSelectedItem(category);
                    if (error == null) {
                        suggestStatus.setForeground(Theme.PURPLE);
                        suggestStatus.setText("AI picked " + category + " (saved to ai_log.txt)");
                    } else {
                        suggestStatus.setForeground(Theme.WARNING);
                        suggestStatus.setText("AI offline (" + error + ") - keyword guess: " + category);
                    }
                } catch (Exception ex) {
                    suggestStatus.setText("Could not suggest a category.");
                }
                suggestButton.setEnabled(true);
            }
        }.execute();
    }

    /** Validates and saves the form; shows budget warnings for expenses. */
    private void saveTransaction() {
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim().replace("RM", ""));
            InputHelper.validateAmount(amount);
            amount = Math.round(amount * 100) / 100.0;
        } catch (NumberFormatException ex) {
            Theme.error(this, "Please enter a valid amount, e.g. 12.50");
            return;
        } catch (InvalidAmountException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        String date;
        try {
            date = LocalDate.parse(dateField.getText().trim()).toString();
        } catch (DateTimeParseException ex) {
            Theme.error(this, "Date must be in the format YYYY-MM-DD, e.g. " + InputHelper.today());
            return;
        }
        String note = noteField.getText().trim().replace("|", "/");
        if (note.isEmpty()) {
            note = "-";
        }
        String label = (String) labelBox.getSelectedItem();

        Transaction t = incomeMode
                ? new Income(tracker.generateId(), username, date, amount, label, note)
                : new Expense(tracker.generateId(), username, date, amount, label, note);
        tracker.addTransaction(t);
        app.save();
        amountField.setText("");
        noteField.setText("");
        setIncomeMode(incomeMode);
        refreshAll();
        Toast.show(this, "Saved " + t.getId() + "  " + InputHelper.formatRM(t.getSignedAmount(), true),
                incomeMode ? Theme.INCOME : Theme.PURPLE);

        Budget b = tracker.findBudget(username, t.getMonth());
        if (t instanceof Expense && b != null) {
            double spent = tracker.getTotalExpense(username, t.getMonth());
            if (b.isExceeded(spent)) {
                JOptionPane.showMessageDialog(this, "You have exceeded your " + t.getMonth() + " budget of "
                        + InputHelper.formatRM(b.getLimit()) + " by " + InputHelper.formatRM(-b.getRemaining(spent))
                        + ".\nTry to pause non-essential spending until next month.",
                        "Budget exceeded", JOptionPane.WARNING_MESSAGE);
            } else if (b.percentUsed(spent) >= 80) {
                JOptionPane.showMessageDialog(this, String.format("Careful! You've used %.0f%% of your budget.%n"
                        + "Only %s left for %s.", b.percentUsed(spent), InputHelper.formatRM(b.getRemaining(spent)),
                        t.getMonth()), "Budget almost used", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // =================================================================== budget & goals

    private JPanel buildBudgetPage() {
        budgetMonthField.setText(InputHelper.currentMonth());
        ModernButton load = ModernButton.ghost("Show", Theme.PURPLE);
        ModernButton set = new ModernButton("Set budget", Theme.PURPLE);
        load.addActionListener(e -> refreshBudget());
        budgetMonthField.addActionListener(e -> refreshBudget());
        set.addActionListener(e -> setBudget());

        budgetInfo.setVerticalAlignment(JLabel.CENTER);
        JPanel ringRow = new JPanel(new BorderLayout(24, 0));
        ringRow.setOpaque(false);
        ringRow.add(budgetRing, BorderLayout.WEST);
        ringRow.add(budgetInfo, BorderLayout.CENTER);

        JPanel top = verticalPanel();
        JLabel monthLabel = Theme.label("Month", Font.BOLD, 12, Theme.TEXT);
        JLabel limitLabel = Theme.label("Limit (RM)", Font.BOLD, 12, Theme.TEXT);
        monthLabel.setPreferredSize(new Dimension(72, 20));
        limitLabel.setPreferredSize(new Dimension(72, 20));
        JPanel controls = row(8, monthLabel, budgetMonthField, load);
        JPanel limitRow = row(8, limitLabel, budgetAmountField, set);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);
        limitRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        ringRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(controls);
        top.add(Box.createVerticalStrut(8));
        top.add(limitRow);
        top.add(Box.createVerticalStrut(18));
        top.add(ringRow);
        top.add(Box.createVerticalStrut(18));
        JLabel barsTitle = Theme.label("Spending by category", Font.BOLD, 13, Theme.TEXT);
        top.add(barsTitle);
        top.add(Box.createVerticalStrut(8));

        JPanel budgetBody = new JPanel(new BorderLayout());
        budgetBody.setOpaque(false);
        budgetBody.add(top, BorderLayout.NORTH);
        budgetBody.add(categoryBars, BorderLayout.CENTER);

        // budget history: every month at once, click a row to open that month
        JScrollPane historyScroll = new JScrollPane(budgetHistoryList, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        historyScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        historyScroll.setOpaque(false);
        historyScroll.getViewport().setOpaque(false);
        historyScroll.getVerticalScrollBar().setUnitIncrement(16);
        historyScroll.setPreferredSize(new Dimension(10, 150));
        JPanel history = new JPanel(new BorderLayout(0, 8));
        history.setOpaque(false);
        history.add(Theme.label("Budget history (click a month to open it)", Font.BOLD, 13, Theme.TEXT),
                BorderLayout.NORTH);
        history.add(historyScroll, BorderLayout.CENTER);
        budgetBody.add(history, BorderLayout.SOUTH);

        // goals
        ModernButton create = new ModernButton("Create goal", Theme.ACCENT);
        create.addActionListener(e -> createGoal());
        goalDeadlineField.setText(LocalDate.now().plusMonths(3).toString());
        JPanel goalForm = new JPanel(new GridLayout(2, 2, 10, 10));
        goalForm.setOpaque(false);
        goalForm.add(labeled("Goal name", goalNameField));
        goalForm.add(labeled("Target (RM)", goalTargetField));
        goalForm.add(labeled("Deadline", goalDeadlineField));
        JPanel createWrap = new JPanel(new BorderLayout());
        createWrap.setOpaque(false);
        createWrap.add(create, BorderLayout.SOUTH);
        goalForm.add(createWrap);

        JPanel goalsBody = new JPanel(new BorderLayout(0, 14));
        goalsBody.setOpaque(false);
        JScrollPane goalScroll = new JScrollPane(goalsList, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        goalScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        goalScroll.setOpaque(false);
        goalScroll.getViewport().setOpaque(false);
        goalsBody.add(goalScroll, BorderLayout.CENTER);
        goalsBody.add(goalForm, BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 0));
        grid.setOpaque(false);
        grid.add(card("Monthly budget", budgetBody));
        grid.add(card("Savings goals", goalsBody));
        return page("Budget & Goals", "Set a limit, watch your progress and save for what matters.", grid);
    }

    /** Updates the ring, the text and the category bars for the chosen month. */
    private void refreshBudget() {
        String month = budgetMonthField.getText().trim();
        if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            Theme.error(this, "Month must be YYYY-MM, e.g. " + InputHelper.currentMonth());
            budgetMonthField.setText(InputHelper.currentMonth());
            month = InputHelper.currentMonth();
        }
        double spent = tracker.getTotalExpense(username, month);
        Budget b = tracker.findBudget(username, month);
        if (b == null) {
            budgetRing.clear("no budget");
            budgetInfo.setText("<html><b style='font-size:14px'>No budget set for " + month + "</b><br><br>"
                    + "<span style='color:#80869E'>Spent so far: " + InputHelper.formatRM(spent)
                    + "<br>Enter a limit above to get warnings at 80% and 100%.</span></html>");
        } else {
            double pct = b.percentUsed(spent);
            budgetRing.setValue(pct, "used");
            String status = b.isExceeded(spent)
                    ? "<span style='color:#EB5757'><b>Over budget by " + InputHelper.formatRM(-b.getRemaining(spent)) + "</b></span>"
                    : pct >= 80 ? "<span style='color:#F0932B'><b>Careful - almost used up</b></span>"
                    : "<span style='color:#00A884'><b>You're on track</b></span>";
            budgetInfo.setText("<html><span style='font-size:13px;color:#80869E'>Budget for " + month + "</span><br>"
                    + "<b style='font-size:18px'>" + InputHelper.formatRM(b.getLimit()) + "</b><br><br>"
                    + "Spent: " + InputHelper.formatRM(spent) + "<br>"
                    + "Left: " + InputHelper.formatRM(Math.max(0, b.getRemaining(spent))) + "<br><br>"
                    + status + "</html>");
        }
        categoryBars.showMonth(month);
        fillBudgetHistory(month);
    }

    /** Lists every month that has a budget (from BudgetTracker.getBudgetsFor), newest first. */
    private void fillBudgetHistory(String selectedMonth) {
        budgetHistoryList.removeAll();
        Budget[] list = tracker.getBudgetsFor(username);
        if (list.length == 0) {
            budgetHistoryList.add(Theme.label("No budgets yet - set your first one above.", Font.PLAIN, 13, Theme.MUTED));
        }
        for (int i = 0; i < list.length; i++) {
            Budget b = list[i];
            double spent = tracker.getTotalExpense(username, b.getMonth());
            double pct = b.percentUsed(spent);
            boolean selected = b.getMonth().equals(selectedMonth);

            JLabel status = Theme.label(b.isExceeded(spent)
                    ? "Over by " + InputHelper.formatRM(-b.getRemaining(spent))
                    : Math.round(pct) + "% used", Font.BOLD, 13, ProgressRing.colorFor(pct));
            JPanel line = new JPanel(new GridLayout(1, 4, 8, 0));
            line.setBackground(selected ? Theme.SOFT_PURPLE : Theme.CARD);
            line.setOpaque(true);
            line.setBorder(new EmptyBorder(7, 10, 7, 10));
            line.add(Theme.label(b.getMonth(), Font.BOLD, 13, Theme.TEXT));
            line.add(Theme.label(InputHelper.formatRM(b.getLimit()), Font.PLAIN, 13, Theme.TEXT));
            line.add(Theme.label(InputHelper.formatRM(spent) + " spent", Font.PLAIN, 13, Theme.MUTED));
            line.add(status);
            line.setAlignmentX(Component.LEFT_ALIGNMENT);
            line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            line.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            String month = b.getMonth();
            line.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    budgetMonthField.setText(month);
                    refreshBudget();
                }
            });
            budgetHistoryList.add(line);
        }
        budgetHistoryList.revalidate();
        budgetHistoryList.repaint();
    }

    private void setBudget() {
        String month = budgetMonthField.getText().trim();
        if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            Theme.error(this, "Month must be YYYY-MM, e.g. " + InputHelper.currentMonth());
            return;
        }
        try {
            double limit = Double.parseDouble(budgetAmountField.getText().trim());
            InputHelper.validateAmount(limit);
            tracker.setBudget(username, month, Math.round(limit * 100) / 100.0);
            app.save();
            budgetAmountField.setText("");
            refreshAll();
            Toast.show(this, "Budget for " + month + " set to " + InputHelper.formatRM(limit), Theme.PURPLE);
        } catch (NumberFormatException ex) {
            Theme.error(this, "Please enter a valid amount, e.g. 800");
        } catch (InvalidAmountException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    /** Rebuilds the goal cards on the Budget & Goals page. */
    private void fillGoalsList() {
        goalsList.removeAll();
        SavingsGoal[] goals = tracker.getGoalsFor(username);
        if (goals.length == 0) {
            goalsList.add(Theme.label("No goals yet - create your first one below.", Font.PLAIN, 13, Theme.MUTED));
        }
        for (int i = 0; i < goals.length; i++) {
            SavingsGoal g = goals[i];
            RoundedPanel box = new RoundedPanel(new BorderLayout(0, 10), new Color(248, 249, 253), null);
            box.setShadow(false);
            box.setRadius(16);
            box.setBorder(new EmptyBorder(14, 16, 14, 16));
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
            box.add(goalProgress(g), BorderLayout.NORTH);

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);
            String due = g.isComplete() ? "Goal reached - well done!"
                    : "<html>" + InputHelper.formatRM(g.getRemaining()) + " to go<br>due " + g.getDeadline() + "</html>";
            bottom.add(Theme.label(due, Font.PLAIN, 12, g.isComplete() ? Theme.INCOME : Theme.MUTED), BorderLayout.CENTER);
            ModernButton add = ModernButton.ghost("+ Add money", Theme.ACCENT);
            ModernButton del = ModernButton.ghost("Delete", Theme.EXPENSE);
            add.setEnabled(!g.isComplete());
            add.addActionListener(e -> addToGoal(g));
            del.addActionListener(e -> deleteGoal(g));
            bottom.add(row(6, add, del), BorderLayout.EAST);
            box.add(bottom, BorderLayout.SOUTH);

            goalsList.add(box);
            goalsList.add(Box.createVerticalStrut(10));
        }
        goalsList.revalidate();
        goalsList.repaint();
    }

    private void createGoal() {
        String name = goalNameField.getText().trim().replace("|", "/");
        if (name.isEmpty()) {
            Theme.error(this, "Give your goal a name, e.g. 'New laptop'.");
            return;
        }
        if (tracker.findGoal(username, name) != null) {
            Theme.error(this, "You already have a goal called '" + name + "'.");
            return;
        }
        try {
            double target = Double.parseDouble(goalTargetField.getText().trim());
            InputHelper.validateAmount(target);
            String deadline = LocalDate.parse(goalDeadlineField.getText().trim()).toString();
            tracker.addGoal(new SavingsGoal(username, name, target, deadline));
            app.save();
            goalNameField.setText("");
            goalTargetField.setText("");
            refreshAll();
            Toast.show(this, "Goal '" + name + "' created", Theme.ACCENT);
        } catch (NumberFormatException ex) {
            Theme.error(this, "Please enter a valid target amount, e.g. 1500");
        } catch (InvalidAmountException ex) {
            Theme.error(this, ex.getMessage());
        } catch (DateTimeParseException ex) {
            Theme.error(this, "Deadline must be YYYY-MM-DD, e.g. " + LocalDate.now().plusMonths(3));
        }
    }

    private void addToGoal(SavingsGoal g) {
        String input = JOptionPane.showInputDialog(this, "How much are you adding to '" + g.getName() + "'? (RM)");
        if (input == null) return;
        try {
            g.addSaving(Double.parseDouble(input.trim()));
            app.save();
            refreshAll();
            Toast.show(this, g.isComplete() ? "Goal reached! Amazing work." : "Added to " + g.getName(), Theme.ACCENT);
        } catch (NumberFormatException ex) {
            Theme.error(this, "Please enter a number, e.g. 50");
        } catch (InvalidAmountException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    private void deleteGoal(SavingsGoal g) {
        if (JOptionPane.showConfirmDialog(this, "Delete the goal '" + g.getName() + "'?", "Delete goal",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            tracker.deleteGoal(username, g.getName());
            app.save();
            refreshAll();
        }
    }

    // =================================================================== reports

    private JPanel buildReportsPage() {
        reportMonthField.setText(InputHelper.currentMonth());
        ModernButton generate = new ModernButton("Generate & save", Theme.PURPLE)
                .withIcon(new NavIcon(NavIcon.REPORT, Color.WHITE, 15));
        generate.addActionListener(e -> generateReport());
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setForeground(Theme.TEXT);
        reportArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        reportArea.setText("Choose a month and click 'Generate & save'.\n\n"
                + "The report includes income, expenses, budget status, spending by category,\n"
                + "savings goals and every transaction, and is saved to the reports folder.");

        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 14));
        c.add(row(10, Theme.label("Month", Font.BOLD, 12, Theme.TEXT), reportMonthField, generate, reportSaved),
                BorderLayout.NORTH);
        c.add(Theme.scroll(reportArea), BorderLayout.CENTER);
        return page("Monthly Report", "A full summary of any month, saved as a text file.", c);
    }

    private void generateReport() {
        String month = reportMonthField.getText().trim();
        if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            Theme.error(this, "Month must be YYYY-MM, e.g. " + InputHelper.currentMonth());
            return;
        }
        String report = reports.buildMonthlyReport(username, month);
        reportArea.setText(report);
        reportArea.setCaretPosition(0);
        String path = "reports/report_" + username + "_" + month + ".txt";
        if (app.getFileManager().writeFile(path, report)) {
            reportSaved.setText("Saved to " + path);
            Toast.show(this, "Report saved", Theme.INCOME);
        }
    }

    // =================================================================== AI coach

    private JPanel buildAIPage() {
        // three feature cards
        JPanel features = new JPanel(new GridLayout(1, 3, 16, 0));
        features.setOpaque(false);
        features.add(aiFeatureCard(NavIcon.WALLET, Theme.ACCENT, "Saving tips",
                "3 personal tips from this month's spending.", "Get tips",
                () -> runAI("Give me saving tips for this month.", () -> assistant.savingTips(username),
                        () -> assistant.offlineSavingTips(username))));
        features.add(aiFeatureCard(NavIcon.TARGET, Theme.PURPLE, "Budget plan",
                "A suggested limit for every category.", "Plan my budget",
                () -> runAI("Plan my budget for this month.", () -> assistant.budgetPlan(username),
                        () -> assistant.offlineBudgetPlan(username))));
        features.add(aiFeatureCard(NavIcon.TAG, Theme.PINK, "Smart categories",
                "AI picks the category from your note.", "Try it",
                () -> showPage(2)));

        // chat
        chatPanel.setBorder(new EmptyBorder(4, 4, 4, 4));
        chatScroll = new JScrollPane(chatPanel);
        chatScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        chatScroll.getViewport().setBackground(Theme.CARD);
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        addBubble("Hi " + username + "! I'm your money coach. Ask me anything about your spending, "
                + "or use the buttons above for saving tips and a budget plan.", false, false);

        String[] quick = {"How can I spend less on food?", "Can I afford a RM300 phone?", "Am I on track this month?"};
        JPanel chips = row(8);
        for (int i = 0; i < quick.length; i++) {
            String q = quick[i];
            ModernButton chip = ModernButton.ghost(q, Theme.PURPLE);
            chip.setFont(Theme.font(Font.PLAIN, 12));
            chip.addActionListener(e -> sendQuestion(q));
            registerAIButton(chip);
            chips.add(chip);
        }

        ModernButton send = new ModernButton("Send", Theme.PURPLE);
        send.addActionListener(e -> sendQuestion(chatInput.getText()));
        chatInput.addActionListener(e -> sendQuestion(chatInput.getText()));
        registerAIButton(send);
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.add(chatInput, BorderLayout.CENTER);
        inputRow.add(send, BorderLayout.EAST);

        JPanel chatBottom = new JPanel(new BorderLayout(0, 10));
        chatBottom.setOpaque(false);
        chatBottom.add(chips, BorderLayout.NORTH);
        chatBottom.add(inputRow, BorderLayout.SOUTH);

        RoundedPanel chatCard = new RoundedPanel(new BorderLayout(0, 12));
        JPanel chatHeader = new JPanel(new BorderLayout());
        chatHeader.setOpaque(false);
        chatHeader.add(Theme.label("Chat with your coach", Font.BOLD, 15, Theme.TEXT), BorderLayout.WEST);
        boolean online = assistant.isOnline();
        JLabel status = Theme.label(online ? "  AI online" : "  Offline mode (no API key) - basic answers",
                Font.BOLD, 12, online ? Theme.INCOME : Theme.WARNING);
        status.setIcon(new StatusDot(online ? Theme.INCOME : Theme.WARNING));
        chatHeader.add(status, BorderLayout.EAST);
        chatCard.add(chatHeader, BorderLayout.NORTH);
        chatCard.add(chatScroll, BorderLayout.CENTER);
        chatCard.add(chatBottom, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(features, BorderLayout.NORTH);
        body.add(chatCard, BorderLayout.CENTER);
        return page("AI Money Coach", "Personal advice based on your real spending. Every reply is saved to ai_log.txt.", body);
    }

    private RoundedPanel aiFeatureCard(int icon, Color color, String title, String text, String button, Runnable action) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 12));
        JLabel iconLabel = new JLabel(new NavIcon(icon, color, 26));
        JPanel t = new JPanel(new BorderLayout(0, 4));
        t.setOpaque(false);
        t.add(Theme.label(title, Font.BOLD, 15, Theme.TEXT), BorderLayout.NORTH);
        t.add(Theme.label(text, Font.PLAIN, 12, Theme.MUTED), BorderLayout.SOUTH);
        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(t, BorderLayout.CENTER);
        ModernButton b = ModernButton.ghost(button, color);
        b.addActionListener(e -> action.run());
        registerAIButton(b);
        c.add(top, BorderLayout.CENTER);
        c.add(row(0, b), BorderLayout.SOUTH);
        return c;
    }

    private void registerAIButton(ModernButton b) {
        if (aiButtonCount < aiButtons.length) {
            aiButtons[aiButtonCount++] = b;
        }
    }

    private void setAIButtonsEnabled(boolean enabled) {
        for (int i = 0; i < aiButtonCount; i++) {
            aiButtons[i].setEnabled(enabled);
        }
    }

    private void sendQuestion(String question) {
        String q = question.trim();
        if (q.isEmpty()) {
            return;
        }
        chatInput.setText("");
        runAI(q, () -> assistant.ask(username, q), AIAssistant::offlineAnswer);
    }

    /**
     * Shows the user's message, runs the AI task in the background and shows the reply.
     * If AIServiceException is thrown, the offline fallback is shown instead.
     */
    private void runAI(String userText, Callable<String> task, Supplier<String> fallback) {
        if (tracker.getTransactionsFor(username, InputHelper.currentMonth()).length == 0) {
            addBubble(userText, true, false);
            addBubble("Record some income or expenses this month first, then I can help.", false, false);
            return;
        }
        addBubble(userText, true, false);
        JPanel thinking = addBubble("Thinking...", false, false);
        setAIButtonsEnabled(false);

        new SwingWorker<String, Void>() {
            private String error = null;

            @Override
            protected String doInBackground() {
                try {
                    return task.call();
                } catch (AIServiceException e) {
                    error = e.getMessage();
                } catch (Exception e) {
                    error = "Unexpected error: " + e.getMessage();
                }
                return fallback.get();
            }

            @Override
            protected void done() {
                chatPanel.remove(thinking);
                String text;
                try {
                    text = get();
                } catch (Exception e) {
                    text = fallback.get();
                }
                if (error == null) {
                    addBubble(text, false, false);
                } else {
                    addBubble("AI is unavailable right now (" + error + ").\nHere's some offline help instead:\n\n"
                            + text.trim(), false, true);
                }
                setAIButtonsEnabled(true);
            }
        }.execute();
    }

    /** Adds a chat bubble: purple on the right for the user, grey (or red) on the left for the coach. */
    private JPanel addBubble(String text, boolean fromUser, boolean isError) {
        JTextArea area = new JTextArea(text);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFont(Theme.font(Font.PLAIN, 14));
        area.setForeground(fromUser ? Color.WHITE : Theme.TEXT);

        // shrink short messages, wrap long ones at 480px
        FontMetrics fm = area.getFontMetrics(area.getFont());
        String[] lines = text.split("\n");
        int longest = 0;
        for (int i = 0; i < lines.length; i++) {
            longest = Math.max(longest, fm.stringWidth(lines[i]));
        }
        int width = Math.min(480, longest + 6);
        area.setSize(new Dimension(width, Short.MAX_VALUE));
        area.setPreferredSize(new Dimension(width, area.getPreferredSize().height));

        Color bg = fromUser ? Theme.PURPLE : (isError ? Theme.SOFT_RED : new Color(241, 243, 250));
        RoundedPanel bubble = new RoundedPanel(new BorderLayout(), bg, null);
        bubble.setShadow(false);
        bubble.setRadius(18);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));
        bubble.add(area, BorderLayout.CENTER);

        JPanel line = new JPanel(new FlowLayout(fromUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 8, 4));
        line.setOpaque(false);
        if (!fromUser) {
            line.add(new JLabel(new NavIcon(NavIcon.SPARKLE, isError ? Theme.EXPENSE : Theme.PURPLE, 18)));
        }
        line.add(bubble);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, line.getPreferredSize().height));
        chatPanel.add(line);
        chatPanel.revalidate();
        chatPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            if (chatScroll != null) {
                chatScroll.getVerticalScrollBar().setValue(chatScroll.getVerticalScrollBar().getMaximum());
            }
        });
        return line;
    }

    // =================================================================== refresh & logout

    /** Reloads every number, chart and list from the tracker. */
    private void refreshAll() {
        String month = InputHelper.currentMonth();
        double income = tracker.getTotalIncome(username, month);
        double expense = tracker.getTotalExpense(username, month);
        animateBalance(tracker.getBalance(username));
        heroIncome.setText(InputHelper.formatRM(income, true));
        heroExpense.setText(InputHelper.formatRM(-expense, true));
        heroNet.setText(InputHelper.formatRM(income - expense, true));

        Budget b = tracker.findBudget(username, month);
        int mood = SenMascot.moodFor(b == null ? -1 : b.percentUsed(expense));
        mascot.setMood(mood);
        moodLabel.setText("<html><body style='width:110px'>" + SenMascot.lineFor(mood) + "</body></html>");
        if (b == null) {
            dashRing.clear("not set");
            dashBudgetText.setText("Set one in Budget & Goals");
            dashBudgetText.setForeground(Theme.MUTED);
        } else {
            double pct = b.percentUsed(expense);
            dashRing.setValue(pct, "used");
            dashBudgetText.setText(b.isExceeded(expense)
                    ? "Over by " + InputHelper.formatRM(-b.getRemaining(expense))
                    : InputHelper.formatRM(b.getRemaining(expense)) + " left of " + InputHelper.formatRM(b.getLimit()));
            dashBudgetText.setForeground(ProgressRing.colorFor(pct));
        }

        donut.showMonth(month);
        trend.repaint();
        fillRecent(recentList, 4);
        fillRecent(addRecentList, 6);
        fillGoalsMini();
        fillGoalsList();
        loadTable();
        refreshBudget();
    }

    private void logout() {
        app.save();
        dispose();
        new LoginFrame(app).setVisible(true);
    }

    /** Coloured circle with the first letter of a category. */
    private static class Dot extends JComponent {
        private Color color;
        private String letter;

        Dot(Color color, String letter) {
            this.color = color;
            this.letter = letter;
            setPreferredSize(new Dimension(36, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
            g2.fillRoundRect(0, 0, 36, 36, 12, 12);
            g2.setColor(color);
            g2.setFont(Theme.font(Font.BOLD, 15));
            int w = g2.getFontMetrics().stringWidth(letter);
            g2.drawString(letter, 18 - w / 2, 23);
            g2.dispose();
        }
    }

    /** A small filled circle used as an online/offline indicator. */
    private static class StatusDot implements javax.swing.Icon {
        private Color color;

        StatusDot(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, 9, 9);
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return 9; }

        @Override
        public int getIconHeight() { return 11; }
    }
    /**
     * A panel that fills the scroll pane's width and only scrolls vertically
     * when the window is shorter than the panel.
     */
    private static class ScrollablePanel extends JPanel implements javax.swing.Scrollable {
        ScrollablePanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }
        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 16; }
        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return r.height; }
        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }
        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() > getPreferredSize().height;
        }
    }
}
