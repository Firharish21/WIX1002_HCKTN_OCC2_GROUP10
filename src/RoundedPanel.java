import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * RoundedPanel - a "card": a panel with rounded corners, a soft shadow and
 * either a flat colour or a diagonal gradient background.
 */
public class RoundedPanel extends JPanel {

    private int radius;
    private Color background;
    private Color gradientEnd;   // null = flat colour
    private boolean shadow = true;
    private boolean decorated = false;   // draws glowing circles and a coin (hero card)

    /** A white card with the default radius and padding. */
    public RoundedPanel(LayoutManager layout) {
        this(layout, Theme.CARD, null);
    }

    /** A card with a flat colour, or a gradient from `background` to `gradientEnd`. */
    public RoundedPanel(LayoutManager layout, Color background, Color gradientEnd) {
        super(layout);
        this.radius = 20;
        this.background = background;
        this.gradientEnd = gradientEnd;
        setOpaque(false);
        setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    public void setCardColor(Color color) {
        this.background = color;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    /** Turns on the decorative circles and gold coin used on the hero card. */
    public void setDecorated(boolean decorated) {
        this.decorated = decorated;
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (shadow) {   // a few transparent layers make a soft shadow
            for (int i = 4; i >= 1; i--) {
                g2.setColor(new Color(30, 34, 90, 6 * (5 - i)));
                g2.fillRoundRect(i - 1, i + 1, w - 2 * i + 2, h - 2 * i, radius + i, radius + i);
            }
        }
        if (gradientEnd != null) {
            g2.setPaint(new GradientPaint(0, 0, background, w, h, gradientEnd));
        } else {
            g2.setColor(background);
        }
        int inset = shadow ? 3 : 0;
        g2.fillRoundRect(0, 0, w - inset, h - inset - 1, radius, radius);
        if (decorated) {
            g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w - inset, h - inset - 1, radius, radius));
            g2.setColor(new Color(255, 255, 255, 26));
            g2.fillOval(w - 210, -90, 260, 260);
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(w - 120, h - 70, 160, 160);
            SenMascot.paintCoin(g2, w - 96, 22, 52, "sen");
            SenMascot.paintCoin(g2, w - 140, 62, 28, "10");
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
