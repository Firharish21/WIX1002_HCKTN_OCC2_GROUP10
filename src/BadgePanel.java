import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * BadgePanel - a row of achievement medals. Earned badges are drawn in colour,
 * locked ones in grey, so students can see what to aim for next.
 * The badges are kept in plain parallel arrays (name, hint, icon, colour, earned).
 */
public class BadgePanel extends JPanel {

    public static final int MAX = 8;
    private String[] names = new String[MAX];
    private String[] hints = new String[MAX];
    private int[] icons = new int[MAX];
    private Color[] colors = new Color[MAX];
    private boolean[] earned = new boolean[MAX];
    private int count = 0;

    public BadgePanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(600, 118));
    }

    /** Removes every badge before the list is rebuilt. */
    public void clear() {
        count = 0;
    }

    /** Adds one badge; ignored if the row is already full. */
    public void addBadge(String name, String hint, int icon, Color color, boolean isEarned) {
        if (count == MAX) return;
        names[count] = name;
        hints[count] = hint;
        icons[count] = icon;
        colors[count] = color;
        earned[count] = isEarned;
        count++;
        repaint();
    }

    /** How many badges are earned. */
    public int getEarnedCount() {
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (earned[i]) n++;
        }
        return n;
    }

    public int getBadgeCount() { return count; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (count == 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int slot = getWidth() / count;
        int d = 54;
        for (int i = 0; i < count; i++) {
            int cx = i * slot + slot / 2;
            int x = cx - d / 2;
            int y = 4;
            Color c = earned[i] ? colors[i] : new Color(205, 202, 220);

            // medal: soft halo, gradient disc, white ring
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), earned[i] ? 40 : 25));
            g2.fillOval(x - 5, y - 5 + 2, d + 10, d + 10);
            g2.setPaint(new GradientPaint(x, y, c.brighter(), x + d, y + d, c));
            g2.fillOval(x, y, d, d);
            g2.setColor(new Color(255, 255, 255, 170));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x + 5, y + 5, d - 10, d - 10);
            new NavIcon(icons[i], Color.WHITE, 22).paintIcon(this, g2, cx - 11, y + d / 2 - 11);

            if (!earned[i]) {   // small padlock
                int lx = x + d - 16;
                int ly = y + d - 16;
                g2.setColor(Theme.MUTED);
                g2.fillOval(lx - 2, ly - 2, 20, 20);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(lx + 4, ly + 7, 9, 7, 2, 2);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawArc(lx + 5, ly + 2, 7, 9, 0, 180);
            }

            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.setColor(earned[i] ? Theme.TEXT : Theme.MUTED);
            centre(g2, names[i], cx, y + d + 22, slot - 8);
            g2.setFont(Theme.font(Font.PLAIN, 11));
            g2.setColor(Theme.MUTED);
            centre(g2, hints[i], cx, y + d + 38, slot - 8);
        }
        g2.dispose();
    }

    /** Draws text centred on cx, cut short with "..." if it is too wide. */
    private void centre(Graphics2D g2, String text, int cx, int y, int maxWidth) {
        FontMetrics fm = g2.getFontMetrics();
        String t = text;
        while (t.length() > 3 && fm.stringWidth(t) > maxWidth) {
            t = t.substring(0, t.length() - 2);
        }
        if (!t.equals(text)) t = t + "...";
        g2.drawString(t, cx - fm.stringWidth(t) / 2, y);
    }
}
