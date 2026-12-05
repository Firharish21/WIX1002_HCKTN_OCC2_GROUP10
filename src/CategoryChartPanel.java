import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * CategoryChartPanel - horizontal bars showing how much of the month's
 * budget each category has used. Each bar is drawn in the category's colour.
 */
public class CategoryChartPanel extends JPanel {

    private BudgetTracker tracker;
    private String username;
    private String month;

    public CategoryChartPanel(BudgetTracker tracker, String username) {
        this.tracker = tracker;
        this.username = username;
        this.month = InputHelper.currentMonth();
        setOpaque(false);
        setPreferredSize(new Dimension(400, 220));
    }

    /** Changes the month shown and redraws the chart. */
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
        if (total == 0) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.drawString("No expenses recorded for " + month + " yet.", 4, 24);
            g2.dispose();
            return;
        }
        Budget budget = tracker.findBudget(username, month);
        double scale = budget != null ? Math.max(budget.getLimit(), total) : total;   // bar width relative to this

        int y = 6;
        int barX = 120;
        int barMax = Math.max(60, getWidth() - barX - 110);
        for (int i = 0; i < Category.getCount(); i++) {
            String cat = Category.get(i);
            double amount = tracker.getExpenseByCategory(username, month, cat);
            if (amount <= 0) continue;

            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.setColor(Theme.TEXT);
            g2.drawString(cat, 4, y + 13);

            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(barX, y + 3, barMax, 12, 12, 12);
            g2.setColor(Theme.categoryColor(cat));
            g2.fillRoundRect(barX, y + 3, (int) Math.max(8, amount / scale * barMax), 12, 12, 12);

            g2.setColor(Theme.MUTED);
            g2.drawString(InputHelper.formatRM(amount), barX + barMax + 12, y + 14);
            y += 30;
        }
        g2.dispose();
    }
}
