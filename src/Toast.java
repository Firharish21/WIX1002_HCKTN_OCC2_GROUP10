import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Point;
import javax.swing.JFrame;
import javax.swing.JWindow;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Toast - a small coloured notification that pops up at the bottom-right
 * of a window for a few seconds, e.g. "Saved T0012".
 */
public class Toast {

    /** Shows a toast over the parent window. */
    public static void show(JFrame parent, String message, Color color) {
        if (parent == null || !parent.isShowing()) {
            return;
        }
        JWindow window = new JWindow(parent);
        try {
            window.setBackground(new Color(0, 0, 0, 0));   // transparent corners where supported
        } catch (UnsupportedOperationException e) {
            // keep square corners
        }
        RoundedPanel panel = new RoundedPanel(new BorderLayout(), color, null);
        panel.setShadow(false);
        panel.setRadius(16);
        panel.setBorder(new EmptyBorder(12, 18, 12, 18));
        panel.add(Theme.label(message, Font.BOLD, 13, Color.WHITE), BorderLayout.CENTER);
        window.setContentPane(panel);
        window.pack();

        Point p = parent.getLocationOnScreen();
        window.setLocation(p.x + parent.getWidth() - window.getWidth() - 28,
                p.y + parent.getHeight() - window.getHeight() - 28);
        window.setVisible(true);

        Timer timer = new Timer(2600, e -> window.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
