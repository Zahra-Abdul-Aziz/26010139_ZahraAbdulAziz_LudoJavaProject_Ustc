import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * First window of the program: Login and Registration (two cards in a CardLayout).
 * Data is stored/checked through UserManager (file handling).
 */
public class LoginFrame extends JFrame {
    private final UserManager userManager = new UserManager();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // login components
    private final JTextField loginUser = new JTextField(16);
    private final JPasswordField loginPass = new JPasswordField(16);
    private final JLabel loginMsg = new JLabel(" ", SwingConstants.CENTER);

    // registration components
    private final JTextField regName = new JTextField(16);
    private final JTextField regUser = new JTextField(16);
    private final JPasswordField regPass = new JPasswordField(16);
    private final JPasswordField regConfirm = new JPasswordField(16);
    private final JLabel regMsg = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame() {
        setTitle("Ludo Game - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 570);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel title = new JLabel("<html><span style='font-size:40px'>"
                + "<span style='color:#dc322f'>L</span><span style='color:#2ea043'>U</span>"
                + "<span style='color:#f0be1e'>D</span><span style='color:#1e64c8'>O</span></span></html>",
                SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(20, 0, 5, 0));

        root.add(buildLoginPanel(), "login");
        root.add(buildRegisterPanel(), "register");

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(root, BorderLayout.CENTER);
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(10, 30, 20, 30));
        JLabel h = new JLabel("Login to play", SwingConstants.CENTER);
        h.setFont(new Font("SansSerif", Font.BOLD, 20));
        addRow(p, 0, null, h);
        addRow(p, 1, "Username", loginUser);
        addRow(p, 2, "Password", loginPass);

        JButton loginBtn = new JButton("Login");
        JButton guestBtn = new JButton("Play as Guest");
        JButton toReg = new JButton("New user? Register here");
        toReg.setBorderPainted(false);
        toReg.setContentAreaFilled(false);
        toReg.setForeground(new Color(30, 100, 200));
        toReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginMsg.setForeground(Color.RED);

        addRow(p, 3, null, loginBtn);
        addRow(p, 4, null, loginMsg);
        addRow(p, 5, null, guestBtn);
        addRow(p, 6, null, toReg);

        loginBtn.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        guestBtn.addActionListener(e -> openGame(User.createGuest()));
        toReg.addActionListener(e -> {
            loginMsg.setText(" ");
            setTitle("Ludo Game - Register");
            cards.show(root, "register");
        });
        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(10, 30, 20, 30));
        JLabel h = new JLabel("Create an account", SwingConstants.CENTER);
        h.setFont(new Font("SansSerif", Font.BOLD, 20));
        addRow(p, 0, null, h);
        addRow(p, 1, "Full name", regName);
        addRow(p, 2, "Username", regUser);
        addRow(p, 3, "Password", regPass);
        addRow(p, 4, "Confirm", regConfirm);

        JButton regBtn = new JButton("Register");
        JButton back = new JButton("\u2190 Back to Login");

        addRow(p, 5, null, regBtn);
        addRow(p, 6, null, regMsg);
        addRow(p, 7, null, back);

        regBtn.addActionListener(e -> doRegister());
        back.addActionListener(e -> showLogin());
        p.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "back");
        p.getActionMap().put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showLogin();
            }
        });
        return p;
    }

    private void showLogin() {
        regMsg.setText(" ");
        setTitle("Ludo Game - Login");
        cards.show(root, "login");
    }

    private void openGame(User user) {
        GameFrame game = new GameFrame(user);
        if (game.isSetupCancelled()) {
            game.dispose();
            loginPass.setText("");
            loginMsg.setText(" ");
            return;
        }
        game.setVisible(true);
        dispose();
    }

    private void addRow(JPanel p, int row, String label, JComponent comp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = row;
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        if (label == null) {
            gc.gridx = 0;
            gc.gridwidth = 2;
            p.add(comp, gc);
        } else {
            gc.gridx = 0;
            p.add(new JLabel(label), gc);
            gc.gridx = 1;
            gc.weightx = 1;
            p.add(comp, gc);
        }
    }

    private void doLogin() {
        String u = loginUser.getText().trim();
        String pw = new String(loginPass.getPassword());
        if (u.isEmpty() || pw.isEmpty()) {
            loginMsg.setText("Enter username and password.");
            return;
        }
        User user = userManager.login(u, pw);
        if (user == null) {
            loginMsg.setText("Invalid username or password.");
            return;
        }
        openGame(user);
    }

    private void doRegister() {
        String err = userManager.register(regName.getText().trim(), regUser.getText().trim(),
                new String(regPass.getPassword()), new String(regConfirm.getPassword()));
        if (err != null) {
            regMsg.setForeground(Color.RED);
            regMsg.setText(err);
            return;
        }
        JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
        loginUser.setText(regUser.getText().trim());
        loginPass.setText("");
        regName.setText("");
        regUser.setText("");
        regPass.setText("");
        regConfirm.setText("");
        regMsg.setText(" ");
        setTitle("Ludo Game - Login");
        cards.show(root, "login");
    }
}
