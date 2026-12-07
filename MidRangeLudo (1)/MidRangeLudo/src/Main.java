import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;

public class Main {

    public static final String APP_NAME = "Ludo Game";
    public static final String VERSION = "1.0";
    public static final String AUTHOR = "Mid-Level Java OOP Project";
    private static final int MIN_JAVA_VERSION = 11;

    private static final Color RED = new Color(0xdc322f);
    private static final Color GREEN = new Color(0x2ea043);
    private static final Color YELLOW = new Color(0xf0be1e);
    private static final Color BLUE = new Color(0x1e64c8);

    public static void main(String[] args) {
        if (handleArguments(args)) return;

        if (!isJavaVersionSupported()) {
            System.err.println(APP_NAME + " needs Java " + MIN_JAVA_VERSION
                    + " or newer. You are using Java " + System.getProperty("java.version"));
            return;
        }

        installErrorHandler();
        applyLookAndFeel();
        prepareDataFolder();

        SwingUtilities.invokeLater(() -> showSplashThenLogin());
    }

    private static boolean handleArguments(String[] args) {
        for (String arg : args) {
            if (arg.equals("--version") || arg.equals("-v")) {
                System.out.println(APP_NAME + " version " + VERSION);
                return true;
            }
            if (arg.equals("--help") || arg.equals("-h")) {
                System.out.println(APP_NAME + " " + VERSION + " - " + AUTHOR);
                System.out.println("Usage: java -cp out Main [options]");
                System.out.println("  -h, --help      show this help");
                System.out.println("  -v, --version   show the version number");
                return true;
            }
        }
        return false;
    }

    private static boolean isJavaVersionSupported() {
        String v = System.getProperty("java.specification.version");
        try {
            if (v.startsWith("1.")) v = v.substring(2);
            return Integer.parseInt(v) >= MIN_JAVA_VERSION;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private static void installErrorHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            try {
                JOptionPane.showMessageDialog(null,
                        "Something went wrong:\n" + error,
                        APP_NAME + " - Error", JOptionPane.ERROR_MESSAGE);
            } catch (HeadlessException ignored) {
            }
        });
    }

    private static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using default look and feel: " + e.getMessage());
        }
    }

    private static void prepareDataFolder() {
        File dir = new File("data");
        if (!dir.exists() && dir.mkdirs()) {
            System.out.println("Created data folder: " + dir.getAbsolutePath());
        }
    }

    private static void showSplashThenLogin() {
        JWindow splash = new JWindow();
        splash.setBackground(new Color(0, 0, 0, 0));
        SplashPanel panel = new SplashPanel();
        splash.setContentPane(panel);
        splash.setSize(420, 260);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        javax.swing.Timer timer = new javax.swing.Timer(30, null);
        timer.addActionListener(e -> {
            panel.advance(2);
            if (panel.isFinished()) {
                timer.stop();
                splash.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        timer.start();
    }

    private static class SplashPanel extends JPanel {
        private int progress = 0;

        SplashPanel() {
            setOpaque(false);
        }

        void advance(int amount) {
            progress = Math.min(100, progress + amount);
            repaint();
        }

        boolean isFinished() {
            return progress >= 100;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 30, 30));
            g2.setColor(new Color(0xd0d0d0));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 30, 30));

            int s = 26, m = 16;
            g2.setColor(RED);    g2.fillRoundRect(m, m, s, s, 8, 8);
            g2.setColor(GREEN);  g2.fillRoundRect(w - m - s, m, s, s, 8, 8);
            g2.setColor(BLUE);   g2.fillRoundRect(m, h - m - s - 40, s, s, 8, 8);
            g2.setColor(YELLOW); g2.fillRoundRect(w - m - s, h - m - s - 40, s, s, 8, 8);

            g2.setFont(new Font("SansSerif", Font.BOLD, 64));
            String word = "LUDO";
            Color[] colors = {RED, GREEN, YELLOW, BLUE};
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(word)) / 2;
            int y = 105;
            for (int i = 0; i < word.length(); i++) {
                String ch = String.valueOf(word.charAt(i));
                g2.setColor(colors[i]);
                g2.drawString(ch, x, y);
                x += fm.stringWidth(ch);
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.setColor(Color.DARK_GRAY);
            String sub = "Java Swing  |  OOP  |  File Handling";
            g2.drawString(sub, (w - g2.getFontMetrics().stringWidth(sub)) / 2, 138);

            int barW = 280, barH = 12;
            int bx = (w - barW) / 2, by = 175;
            g2.setColor(new Color(0xe6e6e6));
            g2.fillRoundRect(bx, by, barW, barH, barH, barH);
            g2.setColor(BLUE);
            g2.fillRoundRect(bx, by, barW * progress / 100, barH, barH, barH);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(Color.GRAY);
            String status = progress < 100 ? "Loading... " + progress + "%" : "Ready!";
            g2.drawString(status, bx, by + 30);
            String ver = "v" + VERSION;
            g2.drawString(ver, bx + barW - g2.getFontMetrics().stringWidth(ver), by + 30);

            g2.dispose();
        }
    }
}
