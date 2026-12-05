import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

/**
 * SenMascot - "Sen", the app's mascot: a gold one-sen coin with a face.
 * Its mood follows the student's budget, so the dashboard reacts to spending:
 * HAPPY under 70% used, OKAY from 70%, WORRIED from 90% and SHOCKED when over.
 * The static paintCoin() method is also used for the logo and the login art.
 */
public class SenMascot extends JComponent {

    public static final int HAPPY = 0;
    public static final int OKAY = 1;
    public static final int WORRIED = 2;
    public static final int SHOCKED = 3;
    public static final int SLEEPY = 4;   // no budget set yet

    private int mood = HAPPY;
    private int size;

    public SenMascot(int size) {
        this.size = size;
        setPreferredSize(new Dimension(size, size + size / 10));
        setOpaque(false);
    }

    /** Picks the mood for a percentage of the budget used (negative = no budget). */
    public static int moodFor(double percentUsed) {
        if (percentUsed < 0) return SLEEPY;
        if (percentUsed > 100) return SHOCKED;
        if (percentUsed >= 90) return WORRIED;
        if (percentUsed >= 70) return OKAY;
        return HAPPY;
    }

    /** What Sen says for each mood, shown beside the mascot. */
    public static String lineFor(int mood) {
        String[] lines = {
            "Looking good! Your budget is well under control.",
            "Steady now. Most of this month's budget is used.",
            "Careful! You are close to your limit.",
            "Oh no, we went over budget. Let's plan the rest of the month.",
            "Zzz... set a monthly budget and I'll keep watch."
        };
        return lines[mood];
    }

    public void setMood(int mood) {
        this.mood = mood;
        repaint();
    }

    public int getMood() { return mood; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = (getWidth() - size) / 2;
        paintMascot(g2, x, 0, size, mood);
        g2.dispose();
    }

    /** A plain gold coin with a label (e.g. "sen") - used for the logo and decorations. */
    public static void paintCoin(Graphics2D g2, int x, int y, int d, String text) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.GOLD_DARK);
        g2.fillOval(x, y + d / 12, d, d);
        g2.setPaint(new GradientPaint(x, y, new Color(255, 214, 102), x + d, y + d, Theme.GOLD));
        g2.fillOval(x, y, d, d);
        g2.setColor(new Color(214, 140, 12, 160));
        g2.setStroke(new BasicStroke(Math.max(1.2f, d / 26f)));
        int r = d / 8;
        g2.drawOval(x + r, y + r, d - 2 * r, d - 2 * r);
        if (text != null) {
            g2.setColor(new Color(150, 90, 0));
            g2.setFont(Theme.font(Font.BOLD, Math.max(8, d * 3 / 10)));
            int tw = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, x + d / 2 - tw / 2, y + d / 2 + d / 10);
        }
    }

    /** Draws Sen at (x, y) with diameter d in the given mood. */
    public static void paintMascot(Graphics2D g2, int x, int y, int d, int mood) {
        paintCoin(g2, x, y, d, null);
        // shine
        g2.setColor(new Color(255, 255, 255, 110));
        g2.fill(new Arc2D.Double(x + d * 0.18, y + d * 0.12, d * 0.3, d * 0.22, 100, 120, Arc2D.OPEN));

        double cx = x + d / 2.0;
        double eyeY = y + d * 0.42;
        double eyeDx = d * 0.15;
        double eyeR = d * 0.055;
        Color ink = new Color(70, 40, 10);
        g2.setColor(ink);
        g2.setStroke(new BasicStroke(Math.max(1.5f, d / 30f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // eyes
        if (mood == SLEEPY) {
            g2.draw(new Arc2D.Double(cx - eyeDx - eyeR * 1.4, eyeY - eyeR, eyeR * 2.8, eyeR * 2, 200, 140, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(cx + eyeDx - eyeR * 1.4, eyeY - eyeR, eyeR * 2.8, eyeR * 2, 200, 140, Arc2D.OPEN));
        } else if (mood == HAPPY) {
            g2.draw(new Arc2D.Double(cx - eyeDx - eyeR * 1.3, eyeY - eyeR, eyeR * 2.6, eyeR * 2.6, 20, 140, Arc2D.OPEN));
            g2.draw(new Arc2D.Double(cx + eyeDx - eyeR * 1.3, eyeY - eyeR, eyeR * 2.6, eyeR * 2.6, 20, 140, Arc2D.OPEN));
        } else {
            double r = mood == SHOCKED ? eyeR * 1.4 : eyeR;
            g2.fill(new java.awt.geom.Ellipse2D.Double(cx - eyeDx - r, eyeY - r, 2 * r, 2 * r));
            g2.fill(new java.awt.geom.Ellipse2D.Double(cx + eyeDx - r, eyeY - r, 2 * r, 2 * r));
            g2.setColor(Color.WHITE);
            double s = r * 0.45;
            g2.fill(new java.awt.geom.Ellipse2D.Double(cx - eyeDx - r * 0.2, eyeY - r * 0.6, s, s));
            g2.fill(new java.awt.geom.Ellipse2D.Double(cx + eyeDx - r * 0.2, eyeY - r * 0.6, s, s));
            g2.setColor(ink);
        }

        // cheeks
        g2.setColor(new Color(245, 110, 110, 110));
        double ch = d * 0.09;
        g2.fill(new java.awt.geom.Ellipse2D.Double(cx - eyeDx * 1.9 - ch / 2, eyeY + d * 0.07, ch, ch * 0.65));
        g2.fill(new java.awt.geom.Ellipse2D.Double(cx + eyeDx * 1.9 - ch / 2, eyeY + d * 0.07, ch, ch * 0.65));
        g2.setColor(ink);

        // mouth
        double my = y + d * 0.62;
        double mw = d * 0.22;
        if (mood == HAPPY) {
            Path2D smile = new Path2D.Double();
            smile.moveTo(cx - mw / 2, my - d * 0.02);
            smile.quadTo(cx, my + d * 0.14, cx + mw / 2, my - d * 0.02);
            smile.closePath();
            g2.setColor(new Color(120, 40, 20));
            g2.fill(smile);
            g2.setColor(ink);
            g2.draw(smile);
        } else if (mood == OKAY) {
            g2.draw(new Arc2D.Double(cx - mw / 2, my - d * 0.08, mw, d * 0.1, 200, 140, Arc2D.OPEN));
        } else if (mood == WORRIED) {
            Path2D wave = new Path2D.Double();
            wave.moveTo(cx - mw / 2, my + d * 0.02);
            wave.quadTo(cx - mw / 4, my - d * 0.03, cx, my + d * 0.02);
            wave.quadTo(cx + mw / 4, my + d * 0.07, cx + mw / 2, my + d * 0.02);
            g2.draw(wave);
            // sweat drop
            g2.setColor(new Color(90, 170, 255));
            double sx = x + d * 0.78;
            double sy = y + d * 0.26;
            Path2D drop = new Path2D.Double();
            drop.moveTo(sx, sy);
            drop.quadTo(sx + d * 0.07, sy + d * 0.1, sx, sy + d * 0.12);
            drop.quadTo(sx - d * 0.07, sy + d * 0.1, sx, sy);
            g2.fill(drop);
        } else if (mood == SHOCKED) {
            g2.setColor(new Color(120, 40, 20));
            g2.fill(new java.awt.geom.Ellipse2D.Double(cx - d * 0.06, my - d * 0.04, d * 0.12, d * 0.14));
        } else {   // sleepy
            g2.draw(new java.awt.geom.Line2D.Double(cx - mw / 4, my, cx + mw / 4, my));
            g2.setFont(Theme.font(Font.BOLD, Math.max(9, d / 7)));
            g2.setColor(Theme.PURPLE);
            g2.drawString("z", (float) (x + d * 0.86), (float) (y + d * 0.18));
            g2.setFont(Theme.font(Font.BOLD, Math.max(7, d / 10)));
            g2.drawString("z", (float) (x + d * 0.98), (float) (y + d * 0.06));
        }
    }
}
