import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * ModernButton - a flat, rounded button that darkens when the mouse is over it.
 * Use the constructor for filled buttons and ghost() for light outline-style buttons.
 */
public class ModernButton extends JButton {

    private Color fill;
    private Color textColor;
    private Color gradientEnd;   // null = flat fill
    private boolean hover = false;

    public ModernButton(String text, Color fill) {
        this(text, fill, Color.WHITE);
    }

    public ModernButton(String text, Color fill, Color textColor) {
        super(text);
        this.fill = fill;
        this.textColor = textColor;
        setForeground(textColor);
        if (Theme.PURPLE.equals(fill)) {
            gradientEnd = Theme.PINK;   // brand buttons fade from violet to pink
        }
        setFont(Theme.font(Font.BOLD, 13));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(8);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    /** A light button with coloured text, for secondary actions. */
    public static ModernButton ghost(String text, Color color) {
        Color light = new Color(color.getRed(), color.getGreen(), color.getBlue(), 28);
        return new ModernButton(text, light, color);
    }

    /** Fills the button with a left-to-right gradient ending in the given colour. */
    public ModernButton withGradient(Color end) {
        this.gradientEnd = end;
        return this;
    }

    /** A button with an icon in front of the text. */
    public ModernButton withIcon(Icon icon) {
        setIcon(icon);
        return this;
    }

    /** Changes the colours, e.g. for the selected side of a toggle. */
    public void setColors(Color fill, Color textColor) {
        this.fill = fill;
        this.textColor = textColor;
        this.gradientEnd = Theme.PURPLE.equals(fill) ? Theme.PINK : null;
        setForeground(textColor);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = fill;
        if (!isEnabled()) {
            c = new Color(200, 204, 216);
        } else if (hover) {
            c = fill.getAlpha() < 255
                    ? new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), Math.min(255, fill.getAlpha() + 30))
                    : fill.darker();
        }
        if (gradientEnd != null && isEnabled()) {
            Color end = hover ? gradientEnd.darker() : gradientEnd;
            g2.setPaint(new java.awt.GradientPaint(0, 0, c, getWidth(), getHeight(), end));
        } else {
            g2.setColor(c);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        setForeground(isEnabled() ? textColor : Color.WHITE);
        super.paintComponent(g);
    }
}
