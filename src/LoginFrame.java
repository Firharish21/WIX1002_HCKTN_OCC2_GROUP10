import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * LoginFrame - the welcome window. The left half is an illustrated banner;
 * the right half switches between "Log in" and "Create account".
 * After login it calls user.openDashboard(), so Students and Admins get
 * their own windows (polymorphism).
 */
public class LoginFrame extends JFrame {

    private BudgetApp app;
    private boolean registerMode = false;

    private JLabel title = Theme.label("Welcome back", Font.BOLD, 26, Theme.TEXT);
    private JLabel subtitle = Theme.label("Log in to see your budget.", Font.PLAIN, 14, Theme.MUTED);
    private JTextField usernameField = Theme.field(18);
    private JPasswordField passwordField = new JPasswordField(18);
    private JPasswordField confirmField = new JPasswordField(18);
    private JLabel confirmLabel = Theme.label("Confirm password", Font.BOLD, 12, Theme.TEXT);
    private ModernButton mainButton = new ModernButton("Log in", Theme.PURPLE);
    private ModernButton switchButton = ModernButton.ghost("New here? Create a student account", Theme.PURPLE);
    private JLabel hint = Theme.label("Demo  demo / demo123     Admin  admin / admin123", Font.PLAIN, 12, Theme.MUTED);

    /** Opens the login window on the Swing event thread. */
    public static void open(BudgetApp app) {
        SwingUtilities.invokeLater(() -> {
            Theme.setup();
            new LoginFrame(app).setVisible(true);
        });
    }

    public LoginFrame(BudgetApp app) {
        super("SpendWise - Student Budget Tracker");
        this.app = app;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                app.save();
                System.exit(0);
            }
        });

        Theme.styleField(passwordField);
        Theme.styleField(confirmField);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.CARD);
        form.setBorder(new EmptyBorder(40, 56, 40, 56));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 6, 0);

        c.gridy = 0; form.add(title, c);
        c.gridy = 1; c.insets = new Insets(0, 0, 26, 0); form.add(subtitle, c);
        c.insets = new Insets(0, 0, 6, 0);
        c.gridy = 2; form.add(Theme.label("Username", Font.BOLD, 12, Theme.TEXT), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 16, 0); form.add(usernameField, c);
        c.insets = new Insets(0, 0, 6, 0);
        c.gridy = 4; form.add(Theme.label("Password", Font.BOLD, 12, Theme.TEXT), c);
        c.gridy = 5; c.insets = new Insets(0, 0, 16, 0); form.add(passwordField, c);
        c.insets = new Insets(0, 0, 6, 0);
        c.gridy = 6; form.add(confirmLabel, c);
        c.gridy = 7; c.insets = new Insets(0, 0, 16, 0); form.add(confirmField, c);
        c.gridy = 8; c.insets = new Insets(8, 0, 10, 0); form.add(mainButton, c);
        c.gridy = 9; c.insets = new Insets(0, 0, 20, 0); form.add(switchButton, c);
        c.gridy = 10; form.add(hint, c);

        mainButton.addActionListener(e -> submit());
        switchButton.addActionListener(e -> setRegisterMode(!registerMode));
        passwordField.addActionListener(e -> submit());
        confirmField.addActionListener(e -> submit());
        getRootPane().setDefaultButton(mainButton);
        setRegisterMode(false);

        getContentPane().add(new BannerPanel(), BorderLayout.WEST);
        getContentPane().add(form, BorderLayout.CENTER);
        setSize(960, 600);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /** Switches the form between logging in and creating an account. */
    private void setRegisterMode(boolean register) {
        registerMode = register;
        title.setText(register ? "Create your account" : "Welcome back");
        subtitle.setText(register ? "Start tracking your money in seconds." : "Log in to see your budget.");
        mainButton.setText(register ? "Create account" : "Log in");
        switchButton.setText(register ? "Already have an account? Log in" : "New here? Create a student account");
        confirmLabel.setVisible(register);
        confirmField.setVisible(register);
        hint.setVisible(!register);
        passwordField.setText("");
        confirmField.setText("");
    }

    /** Logs in, or creates the account, depending on the mode. */
    private void submit() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (registerMode) {
            if (!password.equals(new String(confirmField.getPassword()))) {
                Theme.error(this, "The two passwords do not match.");
                return;
            }
            String error = app.registerStudent(username, password);
            if (error != null) {
                Theme.error(this, error);
                return;
            }
            setRegisterMode(false);
            usernameField.setText(username);
            subtitle.setText("Account created! Log in to start.");
            subtitle.setForeground(Theme.INCOME);
            return;
        }

        User user = app.getUserManager().login(username, password);
        if (user == null) {
            Theme.error(this, "Invalid username or password.");
            passwordField.setText("");
            return;
        }
        dispose();
        user.openDashboard(app).setVisible(true);   // StudentFrame or AdminFrame
    }

    /** The illustrated gradient banner on the left. */
    private static class BannerPanel extends JPanel {
        BannerPanel() {
            setPreferredSize(new Dimension(430, 600));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, w, h, Theme.PURPLE));
            g2.fillRect(0, 0, w, h);

            // decorative circles
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(w - 180, -80, 300, 300);
            g2.fillOval(-90, h - 200, 260, 260);
            g2.setColor(new Color(0, 184, 148, 60));
            g2.fillOval(w - 120, h - 150, 170, 170);

            // floating "coins"
            drawCoin(g2, w - 150, 170, 64);
            drawCoin(g2, w - 92, 238, 40);
            drawCoin(g2, w - 196, 250, 30);

            // text
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 34));
            g2.drawString("SpendWise", 44, 110);
            g2.setFont(Theme.font(Font.PLAIN, 16));
            g2.setColor(new Color(215, 218, 245));
            g2.drawString("Your money, made simple.", 46, 142);

            String[] features = {"Track income & expenses", "Budget alerts before you overspend",
                "Savings goals with progress", "AI money coach & auto-categories"};
            int y = 350;
            for (int i = 0; i < features.length; i++) {
                g2.setColor(Theme.ACCENT);
                g2.fillOval(46, y - 14, 20, 20);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] {51, 55, 62}, new int[] {y - 4, y, y - 8}, 3);
                g2.setFont(Theme.font(Font.PLAIN, 15));
                g2.drawString(features[i], 80, y + 1);
                y += 40;
            }
            g2.dispose();
        }

        /** A simple gold coin with "RM" on it. */
        private void drawCoin(Graphics2D g2, int x, int y, int d) {
            g2.setColor(new Color(240, 180, 40));
            g2.fillOval(x, y + d / 12, d, d);
            g2.setColor(new Color(253, 210, 90));
            g2.fillOval(x, y, d, d);
            g2.setColor(new Color(230, 165, 30));
            g2.setStroke(new BasicStroke(Math.max(1.5f, d / 22f)));
            g2.drawOval(x + d / 7, y + d / 7, d - 2 * d / 7, d - 2 * d / 7);
            g2.setFont(Theme.font(Font.BOLD, Math.max(9, d / 4)));
            int tw = g2.getFontMetrics().stringWidth("RM");
            g2.drawString("RM", x + d / 2 - tw / 2, y + d / 2 + d / 10);
        }
    }
}
