import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * SidebarPanel - the dark navigation bar on the left of the main windows.
 * Shows the app logo, one button per page (with a NavIcon), and the signed-in
 * user with a log-out button at the bottom.
 */
public class SidebarPanel extends JPanel {

    private JPanel itemsPanel = new JPanel();
    private NavItem[] items = new NavItem[10];
    private int itemCount = 0;

    public SidebarPanel(String username, String role, Runnable onLogout) {
        super(new BorderLayout());
        setBackground(Theme.SIDEBAR);
        setOpaque(true);
        setPreferredSize(new Dimension(236, 600));
        setBorder(new EmptyBorder(22, 16, 18, 16));

        // logo
        JPanel logo = new JPanel(new BorderLayout(12, 0));
        logo.setOpaque(false);
        logo.add(new LogoMark(), BorderLayout.WEST);
        JPanel name = new JPanel(new BorderLayout());
        name.setOpaque(false);
        name.add(Theme.wordmark(21, Color.WHITE), BorderLayout.NORTH);
        name.add(Theme.label(Theme.TAGLINE, Font.PLAIN, 11, new Color(175, 165, 215)), BorderLayout.SOUTH);
        logo.add(name, BorderLayout.CENTER);
        logo.setBorder(new EmptyBorder(0, 6, 28, 0));

        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);

        // user chip + logout
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        JPanel user = new JPanel(new BorderLayout(10, 0));
        user.setOpaque(false);
        user.add(new Avatar(username), BorderLayout.WEST);
        JPanel userText = new JPanel(new BorderLayout());
        userText.setOpaque(false);
        userText.add(Theme.label(username, Font.BOLD, 13, Color.WHITE), BorderLayout.NORTH);
        userText.add(Theme.label(role, Font.PLAIN, 11, new Color(160, 165, 200)), BorderLayout.SOUTH);
        user.add(userText, BorderLayout.CENTER);
        NavItem logout = new NavItem("Log out", NavIcon.LOGOUT, -1, onLogout);
        bottom.add(user, BorderLayout.NORTH);
        bottom.add(logout, BorderLayout.SOUTH);

        add(logo, BorderLayout.NORTH);
        add(itemsPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Paints the violet gradient and two faint decorative coins. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, 0, h, Theme.SIDEBAR_END));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 186, 40, 16));
        g2.fillOval(w - 90, h - 260, 170, 170);
        g2.setColor(new Color(236, 72, 153, 18));
        g2.fillOval(-70, h / 2 - 40, 150, 150);
        g2.dispose();
    }

    /** Adds a navigation button. The first one added starts selected. */
    public void addItem(String text, int iconType, Runnable action) {
        NavItem item = new NavItem(text, iconType, itemCount, action);
        items[itemCount] = item;
        itemCount++;
        itemsPanel.add(item);
        itemsPanel.add(Box.createVerticalStrut(6));
        if (itemCount == 1) {
            setActive(0);
        }
    }

    /** Highlights the item at the index. */
    public void setActive(int index) {
        for (int i = 0; i < itemCount; i++) {
            items[i].setActive(i == index);
        }
    }

    /** Clicks the item at the index from code. */
    public void select(int index) {
        items[index].doClick();
    }

    /** One navigation button. */
    private class NavItem extends JButton {
        private boolean active = false;
        private boolean hover = false;
        private NavIcon icon;

        NavItem(String text, int iconType, int index, Runnable action) {
            super(text);
            icon = new NavIcon(iconType, new Color(175, 168, 215));
            setIcon(icon);
            setIconTextGap(14);
            setHorizontalAlignment(LEFT);
            setFont(Theme.font(Font.PLAIN, 14));
            setForeground(new Color(196, 190, 230));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(11, 14, 11, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> {
                if (index >= 0) SidebarPanel.this.setActive(index);
                action.run();
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            icon.setColor(active ? Theme.GOLD : new Color(175, 168, 215));
            setForeground(active ? Color.WHITE : new Color(196, 190, 230));
            setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 14));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hover) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR_ACTIVE, getWidth(), 0, new Color(112, 64, 240, 90)));
                } else {
                    g2.setColor(new Color(255, 255, 255, 14));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (active) {
                    g2.setColor(Theme.GOLD);
                    g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /** The logo: a gold one-sen coin. */
    private static class LogoMark extends JComponent {
        LogoMark() {
            setPreferredSize(new Dimension(44, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            SenMascot.paintCoin(g2, 0, 0, 42, "sen");
            g2.dispose();
        }
    }

    /** A circle with the user's first letter. */
    private static class Avatar extends JComponent {
        private String letter;

        Avatar(String name) {
            letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            setPreferredSize(new Dimension(36, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, Theme.PURPLE, 36, 36, Theme.PINK));
            g2.fillOval(0, 0, 36, 36);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 15));
            int w = g2.getFontMetrics().stringWidth(letter);
            g2.drawString(letter, 18 - w / 2, 23);
            g2.dispose();
        }
    }
}
