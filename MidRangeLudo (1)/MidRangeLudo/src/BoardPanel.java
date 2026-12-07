import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Draws the Ludo board (15 x 15 grid) and the tokens, and reacts to mouse clicks.
 * Uses Java 2D graphics (Graphics2D) - no images are needed.
 */
public class BoardPanel extends JPanel {
    public static final Color[] COLORS = {
            new Color(220, 50, 47),    // Red
            new Color(46, 160, 67),    // Green
            new Color(240, 190, 30),   // Yellow
            new Color(30, 100, 200)    // Blue
    };

    /** The 52 squares of the main track as {row, col}, clockwise starting at Red's start square. */
    private static final int[][] TRACK = buildTrack();

    /** The 5 coloured squares of each player's home column. */
    private static final int[][][] HOME_COL = {
            {{7, 1}, {7, 2}, {7, 3}, {7, 4}, {7, 5}},
            {{1, 7}, {2, 7}, {3, 7}, {4, 7}, {5, 7}},
            {{7, 13}, {7, 12}, {7, 11}, {7, 10}, {7, 9}},
            {{13, 7}, {12, 7}, {11, 7}, {10, 7}, {9, 7}}
    };
    /** Where a token sits once it reached home (inside the centre). */
    private static final int[][] FINAL_CELL = {{7, 6}, {6, 7}, {7, 8}, {8, 7}};
    /** Top-left cell of each player's yard (6x6 coloured corner): {row, col}. */
    private static final int[][] YARD_ORIGIN = {{0, 0}, {0, 9}, {9, 9}, {9, 0}};

    private GameLogic game;
    private List<Integer> movable = new ArrayList<>();
    private Consumer<Integer> tokenClickListener;

    public BoardPanel() {
        setPreferredSize(new Dimension(640, 640));
        setBackground(new Color(250, 247, 240));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setGame(GameLogic game) {
        this.game = game;
        this.movable = new ArrayList<>();
        repaint();
    }

    public void setMovable(List<Integer> tokens) {
        this.movable = new ArrayList<>(tokens);
        repaint();
    }

    public void setTokenClickListener(Consumer<Integer> l) {
        this.tokenClickListener = l;
    }

    private static int[][] buildTrack() {
        List<int[]> l = new ArrayList<>();
        for (int c = 1; c <= 5; c++) l.add(new int[]{6, c});
        for (int r = 5; r >= 0; r--) l.add(new int[]{r, 6});
        l.add(new int[]{0, 7});
        l.add(new int[]{0, 8});
        for (int r = 1; r <= 5; r++) l.add(new int[]{r, 8});
        for (int c = 9; c <= 14; c++) l.add(new int[]{6, c});
        l.add(new int[]{7, 14});
        l.add(new int[]{8, 14});
        for (int c = 13; c >= 9; c--) l.add(new int[]{8, c});
        for (int r = 9; r <= 14; r++) l.add(new int[]{r, 8});
        l.add(new int[]{14, 7});
        l.add(new int[]{14, 6});
        for (int r = 13; r >= 9; r--) l.add(new int[]{r, 6});
        for (int c = 5; c >= 0; c--) l.add(new int[]{8, c});
        l.add(new int[]{7, 0});
        l.add(new int[]{6, 0});
        return l.toArray(new int[0][]);
    }

    private double cell() {
        return Math.min(getWidth(), getHeight()) / 15.0;
    }

    /** Centre of a token in cell units {col, row}, before stacking offsets. */
    private double[] baseCell(Player p, int t) {
        int pos = p.getPos(t);
        int c = p.getColorIndex();
        if (pos == -1) {
            return new double[]{YARD_ORIGIN[c][1] + 1 + (t % 2) * 3 + 0.5,
                    YARD_ORIGIN[c][0] + 1 + (t / 2) * 3 + 0.5};
        }
        int[] rc;
        if (pos <= 50) rc = TRACK[GameLogic.absolute(p, pos)];
        else if (pos <= 55) rc = HOME_COL[c][pos - 51];
        else rc = FINAL_CELL[c];
        return new double[]{rc[1] + 0.5, rc[0] + 0.5};
    }

    /** Pixel position of a token (tokens sharing a square are shifted slightly). */
    private Point2D tokenPoint(Player p, int t) {
        double s = cell();
        double[] b = baseCell(p, t);
        int same = 0;
        outer:
        for (Player q : game.getPlayers()) {
            for (int i = 0; i < 4; i++) {
                if (q == p && i == t) break outer;
                double[] o = baseCell(q, i);
                if (Math.abs(o[0] - b[0]) < 0.01 && Math.abs(o[1] - b[1]) < 0.01) same++;
            }
        }
        return new Point2D(b[0] * s + same * s * 0.16, b[1] * s - same * s * 0.12);
    }

    private static class Point2D {
        final double x, y;
        Point2D(double x, double y) { this.x = x; this.y = y; }
    }

    private void handleClick(int mx, int my) {
        if (game == null || tokenClickListener == null) return;
        Player p = game.getCurrentPlayer();
        double r = cell() * 0.4;
        for (int t : movable) {
            Point2D pt = tokenPoint(p, t);
            if (Math.hypot(mx - pt.x, my - pt.y) <= r) {
                tokenClickListener.accept(t);
                return;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = cell();

        // 1. Four coloured yards
        for (int c = 0; c < 4; c++) {
            int r0 = YARD_ORIGIN[c][0], c0 = YARD_ORIGIN[c][1];
            g2.setColor(COLORS[c]);
            g2.fill(new Rectangle((int) (c0 * s), (int) (r0 * s), (int) (6 * s), (int) (6 * s)));
            g2.setColor(new Color(255, 255, 255, 235));
            g2.fillRoundRect((int) ((c0 + 1) * s), (int) ((r0 + 1) * s), (int) (4 * s), (int) (4 * s), 30, 30);
            g2.setColor(COLORS[c].brighter());
            for (int t = 0; t < 4; t++) {
                double cx = (c0 + 1 + (t % 2) * 3 + 0.5) * s, cy = (r0 + 1 + (t / 2) * 3 + 0.5) * s;
                g2.fillOval((int) (cx - s * 0.42), (int) (cy - s * 0.42), (int) (s * 0.84), (int) (s * 0.84));
            }
        }

        // 2. Main track squares
        for (int i = 0; i < TRACK.length; i++) {
            int r = TRACK[i][0], c = TRACK[i][1];
            boolean start = i % 13 == 0;
            g2.setColor(start ? COLORS[i / 13] : Color.WHITE);
            g2.fillRect((int) (c * s), (int) (r * s), (int) s + 1, (int) s + 1);
            g2.setColor(new Color(90, 90, 90));
            g2.drawRect((int) (c * s), (int) (r * s), (int) s, (int) s);
            if (i % 13 == 8) drawStar(g2, (c + 0.5) * s, (r + 0.5) * s, s * 0.32);
        }

        // 3. Home columns
        for (int c = 0; c < 4; c++) {
            for (int[] rc : HOME_COL[c]) {
                g2.setColor(COLORS[c]);
                g2.fillRect((int) (rc[1] * s), (int) (rc[0] * s), (int) s + 1, (int) s + 1);
                g2.setColor(new Color(90, 90, 90));
                g2.drawRect((int) (rc[1] * s), (int) (rc[0] * s), (int) s, (int) s);
            }
        }

        // 4. Centre triangles
        drawTriangle(g2, COLORS[0], 6 * s, 6 * s, 6 * s, 9 * s, 7.5 * s, 7.5 * s);
        drawTriangle(g2, COLORS[1], 6 * s, 6 * s, 9 * s, 6 * s, 7.5 * s, 7.5 * s);
        drawTriangle(g2, COLORS[2], 9 * s, 6 * s, 9 * s, 9 * s, 7.5 * s, 7.5 * s);
        drawTriangle(g2, COLORS[3], 6 * s, 9 * s, 9 * s, 9 * s, 7.5 * s, 7.5 * s);

        // 5. Highlight the yard of the current player
        if (game != null && !game.isGameOver()) {
            int c = game.getCurrentPlayer().getColorIndex();
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(4));
            g2.drawRect((int) (YARD_ORIGIN[c][1] * s) + 2, (int) (YARD_ORIGIN[c][0] * s) + 2,
                    (int) (6 * s) - 4, (int) (6 * s) - 4);
        }

        // 6. Tokens
        if (game != null) {
            double rad = s * 0.36;
            for (Player p : game.getPlayers()) {
                boolean isCurrent = p == game.getCurrentPlayer();
                for (int t = 0; t < 4; t++) {
                    Point2D pt = tokenPoint(p, t);
                    g2.setColor(COLORS[p.getColorIndex()].darker());
                    g2.fillOval((int) (pt.x - rad), (int) (pt.y - rad), (int) (rad * 2), (int) (rad * 2));
                    g2.setColor(COLORS[p.getColorIndex()]);
                    g2.fillOval((int) (pt.x - rad + 2), (int) (pt.y - rad + 2), (int) (rad * 2 - 4), (int) (rad * 2 - 4));
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval((int) (pt.x - rad), (int) (pt.y - rad), (int) (rad * 2), (int) (rad * 2));
                    g2.setFont(new Font("SansSerif", Font.BOLD, (int) (s * 0.4)));
                    String label = String.valueOf(t + 1);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.setColor(Color.WHITE);
                    g2.drawString(label, (float) (pt.x - fm.stringWidth(label) / 2.0),
                            (float) (pt.y + fm.getAscent() / 2.0 - 2));
                    if (isCurrent && movable.contains(t)) {
                        g2.setColor(Color.MAGENTA);
                        g2.setStroke(new BasicStroke(4));
                        g2.drawOval((int) (pt.x - rad - 4), (int) (pt.y - rad - 4),
                                (int) (rad * 2 + 8), (int) (rad * 2 + 8));
                    }
                }
            }
        }
        g2.dispose();
    }

    private void drawTriangle(Graphics2D g2, Color c, double x1, double y1, double x2, double y2, double x3, double y3) {
        Polygon poly = new Polygon(new int[]{(int) x1, (int) x2, (int) x3},
                new int[]{(int) y1, (int) y2, (int) y3}, 3);
        g2.setColor(c);
        g2.fillPolygon(poly);
        g2.setColor(new Color(90, 90, 90));
        g2.setStroke(new BasicStroke(1));
        g2.drawPolygon(poly);
    }

    private void drawStar(Graphics2D g2, double cx, double cy, double r) {
        int pts = 5;
        int[] xs = new int[pts * 2], ys = new int[pts * 2];
        for (int i = 0; i < pts * 2; i++) {
            double ang = Math.PI / 2 + i * Math.PI / pts;
            double rr = (i % 2 == 0) ? r : r * 0.45;
            xs[i] = (int) (cx + rr * Math.cos(ang));
            ys[i] = (int) (cy - rr * Math.sin(ang));
        }
        g2.setColor(new Color(150, 150, 150));
        g2.fillPolygon(xs, ys, pts * 2);
    }
}
