import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.JPanel;

/**
 * TrendChartPanel - grouped bar chart of income vs expenses for the last 6 months.
 * The numbers come from ReportGenerator.getMonthlyTrend(), which returns a 2D array.
 */
public class TrendChartPanel extends JPanel {

    private static final int MONTHS = 6;

    private ReportGenerator reports;
    private String username;

    public TrendChartPanel(BudgetTracker tracker, String username) {
        this.reports = new ReportGenerator(tracker);
        this.username = username;
        setOpaque(false);
        setPreferredSize(new Dimension(420, 220));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String[] months = ReportGenerator.monthLabels(InputHelper.currentMonth(), MONTHS);
        double[][] data = reports.getMonthlyTrend(username, InputHelper.currentMonth(), MONTHS);

        // largest value decides the scale
        double max = 1;
        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                max = Math.max(max, data[i][j]);
            }
        }
        max = Math.ceil(max / 100) * 100;

        int left = 52;
        int right = 8;
        int top = 28;
        int bottom = 26;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;

        // legend
        g2.setFont(Theme.font(Font.PLAIN, 12));
        drawLegend(g2, getWidth() - 170, 12, Theme.INCOME, "Income");
        drawLegend(g2, getWidth() - 90, 12, Theme.EXPENSE, "Expenses");

        // grid lines and y labels
        g2.setStroke(new BasicStroke(1f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + plotH - plotH * i / 4;
            g2.setColor(Theme.BORDER);
            g2.drawLine(left, y, left + plotW, y);
            g2.setColor(Theme.MUTED);
            String label = "RM" + (int) (max * i / 4);
            g2.drawString(label, left - fm.stringWidth(label) - 8, y + 4);
        }

        // bars
        int group = plotW / MONTHS;
        int barW = Math.max(6, group / 4);
        for (int i = 0; i < MONTHS; i++) {
            int gx = left + i * group + group / 2;
            for (int j = 0; j < 2; j++) {
                int h = (int) (data[i][j] / max * plotH);
                int bx = gx - barW - 2 + j * (barW + 4);
                g2.setColor(j == 0 ? Theme.INCOME : Theme.EXPENSE);
                if (h > 0) {
                    g2.fillRoundRect(bx, top + plotH - h, barW, h, 6, 6);
                    g2.fillRect(bx, top + plotH - Math.min(h, 3), barW, Math.min(h, 3));
                }
            }
            String name = YearMonth.parse(months[i]).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            g2.setColor(i == MONTHS - 1 ? Theme.TEXT : Theme.MUTED);
            g2.setFont(Theme.font(i == MONTHS - 1 ? Font.BOLD : Font.PLAIN, 12));
            fm = g2.getFontMetrics();
            g2.drawString(name, gx - fm.stringWidth(name) / 2, getHeight() - 6);
        }
        g2.dispose();
    }

    private void drawLegend(Graphics2D g2, int x, int y, java.awt.Color color, String text) {
        g2.setColor(color);
        g2.fillRoundRect(x, y - 9, 10, 10, 4, 4);
        g2.setColor(Theme.MUTED);
        g2.drawString(text, x + 16, y);
    }
}
