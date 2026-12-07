import javax.swing.JPanel;
import java.awt.*;

/** Custom component that draws a dice face (1-6) using Java 2D graphics. */
public class DicePanel extends JPanel {
    private int value = 1;
    // which of the 9 grid cells (0..8) carry a dot for each face
    private static final int[][] DOTS = {
            {}, {4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}
    };

    public DicePanel() {
        setPreferredSize(new Dimension(100, 100));
        setMaximumSize(new Dimension(100, 100));
        setOpaque(false);
    }

    public void setValue(int v) {
        value = v;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = Math.min(getWidth(), getHeight()) - 8;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(4, 4, w, w, 24, 24);
        g2.setColor(new Color(60, 60, 60));
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(4, 4, w, w, 24, 24);
        int d = w / 6;
        for (int cell : DOTS[value]) {
            int cx = 4 + (int) (w * (0.25 + 0.25 * (cell % 3)));
            int cy = 4 + (int) (w * (0.25 + 0.25 * (cell / 3)));
            g2.fillOval(cx - d / 2, cy - d / 2, d, d);
        }
        g2.dispose();
    }
}
