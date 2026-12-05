import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Theme - the app's design system: colours, fonts and factory methods for
 * styled labels, fields, tables and page headers, so every screen looks the same.
 */
public class Theme {

    // ---- colours (SENsible brand: royal violet + "sen" coin gold) ----
    public static final Color BG = new Color(247, 245, 252);
    public static final Color SIDEBAR = new Color(22, 16, 52);
    public static final Color SIDEBAR_END = new Color(52, 26, 98);   // bottom of the sidebar gradient
    public static final Color SIDEBAR_ACTIVE = new Color(66, 48, 130);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(232, 228, 243);
    public static final Color TEXT = new Color(28, 22, 54);
    public static final Color MUTED = new Color(122, 116, 150);
    public static final Color ACCENT = new Color(0, 184, 148);       // mint
    public static final Color PURPLE = new Color(112, 64, 240);      // brand violet
    public static final Color PINK = new Color(236, 72, 153);        // second hero colour
    public static final Color GOLD = new Color(255, 186, 40);        // the "sen" coin
    public static final Color GOLD_DARK = new Color(214, 140, 12);
    public static final Color SOFT_GOLD = new Color(255, 245, 219);
    public static final Color INCOME = new Color(0, 168, 132);
    public static final Color EXPENSE = new Color(235, 87, 87);
    public static final Color WARNING = new Color(240, 147, 43);
    public static final Color SOFT_PURPLE = new Color(240, 235, 255);
    public static final Color SOFT_RED = new Color(253, 236, 236);

    /** The app's name, used in every window title. */
    public static final String APP_NAME = "SENsible";
    public static final String TAGLINE = "Every sen makes sense.";

    /** Colours for chart slices, one per category (wraps around if there are more). */
    public static final Color[] CHART = {
        new Color(112, 64, 240), new Color(0, 184, 148), new Color(236, 72, 153), new Color(9, 132, 227),
        new Color(255, 186, 40), new Color(249, 115, 22), new Color(6, 182, 212), new Color(167, 139, 250)
    };

    /** A font in the app's typeface. */
    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    /** Applies the base look and feel and default fonts. Call once before opening any window. */
    public static void setup() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look and feel
        }
        Font body = font(Font.PLAIN, 13);
        String[] keys = {"Label.font", "Button.font", "TextField.font", "PasswordField.font", "ComboBox.font",
            "Table.font", "TableHeader.font", "TextArea.font", "List.font", "OptionPane.messageFont", "ToolTip.font"};
        for (int i = 0; i < keys.length; i++) {
            UIManager.put(keys[i], body);
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.selectionBackground", SOFT_PURPLE);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ScrollBar.width", 10);
    }

    /** A label with the given style, size and colour. */
    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** The two-colour wordmark: "SEN" in coin gold, "sible" in the given colour. */
    public static JLabel wordmark(int size, Color rest) {
        String hex = String.format("#%02x%02x%02x", rest.getRed(), rest.getGreen(), rest.getBlue());
        JLabel l = new JLabel("<html><span style='color:#ffba28'>SEN</span><span style='color:" + hex + "'>sible</span></html>");
        l.setFont(font(Font.BOLD, size));
        return l;
    }

    /** A text field with a soft rounded border. */
    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        styleField(f);
        return f;
    }

    /** Applies the soft border and padding to any text field (also password fields). */
    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEXT);
        f.setBackground(CARD);
        f.setCaretColor(PURPLE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    /** Styles a combo box to match the text fields. */
    public static void styleCombo(JComboBox<String> box) {
        box.setFont(font(Font.PLAIN, 14));
        box.setBackground(CARD);
        box.setForeground(TEXT);
        box.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    /** Title and subtitle shown at the top of each page. */
    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 2, 16, 0));
        p.add(label(title, Font.BOLD, 26, TEXT), BorderLayout.NORTH);
        p.add(label(subtitle, Font.PLAIN, 13, MUTED), BorderLayout.CENTER);
        // a short violet-to-pink accent bar under the title
        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new java.awt.GradientPaint(0, 0, PURPLE, 56, 0, PINK));
                g2.fillRoundRect(0, 4, 56, 4, 4, 4);
                g2.setColor(GOLD);
                g2.fillOval(62, 3, 6, 6);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new java.awt.Dimension(80, 10));
        p.add(bar, BorderLayout.SOUTH);
        return p;
    }

    /** Small bold section title used inside cards. */
    public static JLabel cardTitle(String text) {
        JLabel l = label(text, Font.BOLD, 15, TEXT);
        l.setBorder(new EmptyBorder(0, 0, 10, 0));
        return l;
    }

    /** Gives a JTable the clean card style; amounts are coloured green or red. */
    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.setSelectionBackground(SOFT_PURPLE);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(CARD);
        table.setFont(font(Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setFont(font(Font.BOLD, 12));
                l.setForeground(MUTED);
                l.setBackground(BG);
                l.setBorder(new EmptyBorder(8, 12, 8, 12));
                return l;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setForeground(TEXT);
                l.setFont(font(Font.PLAIN, 13));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                String text = v == null ? "" : v.toString();
                if (text.startsWith("+") || text.equals("INCOME")) {
                    l.setForeground(INCOME);
                    l.setFont(font(Font.BOLD, 13));
                } else if (text.startsWith("-") && text.length() > 1 || text.equals("EXPENSE")) {
                    l.setForeground(EXPENSE);
                    l.setFont(font(Font.BOLD, 13));
                }
                if (!s) {
                    l.setBackground(r % 2 == 0 ? CARD : new Color(250, 251, 254));
                }
                return l;
            }
        });
    }

    /** A scroll pane without the default grey border. */
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** The chart colour for a category, based on its position in the category list. */
    public static Color categoryColor(String category) {
        for (int i = 0; i < Category.getCount(); i++) {
            if (Category.get(i).equalsIgnoreCase(category)) {
                return CHART[i % CHART.length];
            }
        }
        return MUTED;
    }

    /** Shows an error message box. */
    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Oops", JOptionPane.ERROR_MESSAGE);
    }
}
