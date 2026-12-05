import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import javax.swing.JComponent;

/**
 * ProgressRing - a circular gauge for budget use. The colour changes from
 * mint (safe) to orange (80% or more) to red (over budget).
 */
public class ProgressRing extends JComponent {

    private double percent = 0;
    private String caption = "used";
    private boolean empty = true;

    public ProgressRing(int size) {
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
    }

    /** Sets the percent shown (can be over 100) and the small caption under it. */
    public void setValue(double percent, String caption) {
        this.percent = percent;
        this.caption = caption;
        this.empty = false;
        repaint();
    }

    /** Shows an empty ring with a message, e.g. when no budget is set. */
    public void clear(String caption) {
        this.empty = true;
        this.caption = caption;
        repaint();
    }

    /** Colour for a usage level. */
    public static Color colorFor(double percent) {
        if (percent > 100) return Theme.EXPENSE;
        if (percent >= 80) return Theme.WARNING;
        return Theme.ACCENT;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight());
        int thickness = Math.max(8, size / 9);
        int x = (getWidth() - size) / 2 + thickness / 2;
        int y = (getHeight() - size) / 2 + thickness / 2;
        int d = size - thickness;

        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.BORDER);
        g2.drawOval(x, y, d, d);

        String big = "--";
        if (!empty) {
            g2.setColor(colorFor(percent));
            g2.draw(new Arc2D.Double(x, y, d, d, 90, -360 * Math.min(100, percent) / 100, Arc2D.OPEN));
            big = String.format("%.0f%%", percent);
        }

        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, Math.max(14, size / 5)));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(big, getWidth() / 2 - fm.stringWidth(big) / 2, getHeight() / 2 + fm.getAscent() / 3);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, Math.max(10, size / 12)));
        fm = g2.getFontMetrics();
        g2.drawString(caption, getWidth() / 2 - fm.stringWidth(caption) / 2, getHeight() / 2 + size / 6 + 4);
        g2.dispose();
    }
}
