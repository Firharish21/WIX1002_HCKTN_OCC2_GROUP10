import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import javax.swing.JPanel;

/**
 * DonutChartPanel - a donut chart of one month's spending per category,
 * with the total in the middle and a legend (amount and percent) on the right.
 */
public class DonutChartPanel extends JPanel {

    private BudgetTracker tracker;
    private String username;
    private String month;

    public DonutChartPanel(BudgetTracker tracker, String username) {
        this.tracker = tracker;
        this.username = username;
        this.month = InputHelper.currentMonth();
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
    }

    /** Changes the month shown and redraws. */
    public void showMonth(String month) {
        this.month = month;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double total = tracker.getTotalExpense(username, month);
        int size = Math.min(getHeight() - 10, (int) (getWidth() * 0.42));
        int thickness = Math.max(14, size / 6);
        int x = 8 + thickness / 2;
        int y = (getHeight() - size) / 2 + thickness / 2;
        int d = size - thickness;

        // empty ring as the background track
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.BORDER);
        g2.drawOval(x, y, d, d);

        if (total == 0) {
            drawCenter(g2, x, y, d, "RM0", "no expenses");
            g2.dispose();
            return;
        }

        // one arc per category
        double start = 90;
        int legendY = Math.max(18, getHeight() / 2 - Category.getCount() * 12);
        int legendX = 8 + size + 24;
        for (int i = 0; i < Category.getCount(); i++) {
            String cat = Category.get(i);
            double amount = tracker.getExpenseByCategory(username, month, cat);
            if (amount <= 0) continue;
            double sweep = amount / total * 360;
            g2.setColor(Theme.categoryColor(cat));
            g2.draw(new Arc2D.Double(x, y, d, d, start, -sweep, Arc2D.OPEN));
            start -= sweep;

            // legend row
            g2.fillRoundRect(legendX, legendY - 9, 10, 10, 4, 4);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.drawString(cat, legendX + 18, legendY);
            g2.setColor(Theme.MUTED);
            String value = String.format("%s  %.0f%%", InputHelper.formatRM(amount), amount / total * 100);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(value, getWidth() - fm.stringWidth(value) - 6, legendY);
            legendY += 26;
        }
        drawCenter(g2, x, y, d, InputHelper.formatRM(total), "spent");
        g2.dispose();
    }

    /** Draws the big total and the small caption in the middle of the ring. */
    private void drawCenter(Graphics2D g2, int x, int y, int d, String big, String small) {
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(big, x + d / 2 - fm.stringWidth(big) / 2, y + d / 2 + 2);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        fm = g2.getFontMetrics();
        g2.drawString(small, x + d / 2 - fm.stringWidth(small) / 2, y + d / 2 + 18);
    }
}
