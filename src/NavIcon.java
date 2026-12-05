import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * NavIcon - small line icons drawn with Java 2D (no image files needed).
 * The type constant decides which picture is drawn.
 */
public class NavIcon implements Icon {

    public static final int DASHBOARD = 0;
    public static final int LIST = 1;
    public static final int PLUS = 2;
    public static final int TARGET = 3;
    public static final int REPORT = 4;
    public static final int SPARKLE = 5;
    public static final int LOGOUT = 6;
    public static final int USERS = 7;
    public static final int TAG = 8;
    public static final int WALLET = 9;

    private int type;
    private int size;
    private Color color;

    public NavIcon(int type, Color color) {
        this(type, color, 18);
    }

    public NavIcon(int type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    @Override
    public int getIconWidth() { return size; }

    @Override
    public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(size / 18.0, size / 18.0);   // icons are drawn on an 18 x 18 grid
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case DASHBOARD:
                g2.drawRoundRect(1, 1, 7, 7, 3, 3);
                g2.drawRoundRect(10, 1, 7, 5, 3, 3);
                g2.drawRoundRect(10, 8, 7, 9, 3, 3);
                g2.drawRoundRect(1, 10, 7, 7, 3, 3);
                break;
            case LIST:
                for (int i = 0; i < 3; i++) {
                    g2.fillOval(1, 2 + i * 6, 3, 3);
                    g2.drawLine(7, 3 + i * 6, 17, 3 + i * 6);
                }
                break;
            case PLUS:
                g2.drawOval(1, 1, 16, 16);
                g2.drawLine(9, 5, 9, 13);
                g2.drawLine(5, 9, 13, 9);
                break;
            case TARGET:
                g2.drawOval(1, 1, 16, 16);
                g2.drawOval(5, 5, 8, 8);
                g2.fillOval(8, 8, 3, 3);
                break;
            case REPORT:
                g2.drawRoundRect(3, 1, 12, 16, 3, 3);
                g2.drawLine(6, 6, 12, 6);
                g2.drawLine(6, 9, 12, 9);
                g2.drawLine(6, 12, 10, 12);
                break;
            case SPARKLE:
                Path2D star = new Path2D.Double();
                star.moveTo(8, 1);
                star.quadTo(9, 7, 15, 8);
                star.quadTo(9, 9, 8, 15);
                star.quadTo(7, 9, 1, 8);
                star.quadTo(7, 7, 8, 1);
                g2.fill(star);
                g2.fillOval(13, 1, 4, 4);
                g2.fillOval(14, 13, 3, 3);
                break;
            case LOGOUT:
                g2.drawRoundRect(1, 2, 9, 14, 3, 3);
                g2.drawLine(7, 9, 17, 9);
                g2.drawLine(14, 6, 17, 9);
                g2.drawLine(14, 12, 17, 9);
                break;
            case USERS:
                g2.drawOval(4, 1, 7, 7);
                g2.drawArc(1, 10, 13, 12, 0, 180);
                g2.drawArc(12, 4, 5, 5, -90, 270);
                break;
            case TAG:
                Path2D tag = new Path2D.Double();
                tag.moveTo(1, 2);
                tag.lineTo(9, 2);
                tag.lineTo(17, 10);
                tag.lineTo(10, 17);
                tag.lineTo(1, 9);
                tag.closePath();
                g2.draw(tag);
                g2.fillOval(4, 5, 3, 3);
                break;
            default:   // WALLET
                g2.drawRoundRect(1, 4, 16, 12, 4, 4);
                g2.drawLine(3, 4, 13, 1);
                g2.fillOval(12, 9, 3, 3);
                break;
        }
        g2.dispose();
    }
}
