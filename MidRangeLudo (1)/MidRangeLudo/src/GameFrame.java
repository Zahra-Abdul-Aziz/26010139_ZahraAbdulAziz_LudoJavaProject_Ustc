import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Main game window: board on the left, controls on the right.
 * Acts as the CONTROLLER - it connects the GameLogic (model) with the BoardPanel (view).
 */
public class GameFrame extends JFrame {
    private final User user;
    private final ScoreManager scores = new ScoreManager();
    private final BoardPanel board = new BoardPanel();
    private final DicePanel dicePanel = new DicePanel();
    private final JButton rollBtn = new JButton("Roll Dice");
    private final JLabel turnLabel = new JLabel(" ");
    private final JTextArea log = new JTextArea();
    private final Random rnd = new Random();
    private GameLogic game;
    private int generation = 0;     // used to ignore old timers after New Game / Load Game
    private boolean locked = false; // blocks clicks while a move is automatic
    private boolean setupCancelled = false;

    public GameFrame(User user) {
        this.user = user;
        setTitle("Ludo Game - Player: " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(board, BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        pack();
        setLocationRelativeTo(null);

        board.setTokenClickListener(this::onTokenClicked);

        // ask for game setup (falls back to 2 players vs computer if cancelled)
        if (!showSetupDialog(true)) setupCancelled = true;
    }

    public boolean isSetupCancelled() {
        return setupCancelled;
    }

    private JPanel buildSidePanel() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        side.setPreferredSize(new Dimension(280, 640));

        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 15));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        dicePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        rollBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        rollBtn.addActionListener(e -> {
            if (game != null && !game.isRolled() && !game.isGameOver()) animateRoll();
        });

        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(log);
        scroll.setPreferredSize(new Dimension(250, 220));

        JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
        JButton newBtn = new JButton("New Game");
        JButton saveBtn = new JButton("Save Game");
        JButton loadBtn = new JButton("Load Game");
        JButton lbBtn = new JButton("Leaderboard");
        JButton histBtn = new JButton("History");
        JButton outBtn = new JButton(user.isGuest() ? "Back to Login" : "Logout");
        buttons.add(newBtn);
        buttons.add(saveBtn);
        buttons.add(loadBtn);
        buttons.add(lbBtn);
        buttons.add(histBtn);
        buttons.add(outBtn);
        buttons.setMaximumSize(new Dimension(260, 120));

        if (user.isGuest()) {
            saveBtn.setEnabled(false);
            loadBtn.setEnabled(false);
            saveBtn.setToolTipText("Log in to save games");
            loadBtn.setToolTipText("Log in to load games");
        }

        newBtn.addActionListener(e -> showSetupDialog(false));
        saveBtn.addActionListener(e -> saveGame());
        loadBtn.addActionListener(e -> loadGame());
        lbBtn.addActionListener(e -> showLeaderboard());
        histBtn.addActionListener(e -> showHistory());
        outBtn.addActionListener(e -> {
            if (game != null && !game.isGameOver()) {
                int c = JOptionPane.showConfirmDialog(this,
                        "Leave the current game and go back to the login screen?",
                        outBtn.getText(), JOptionPane.YES_NO_OPTION);
                if (c != JOptionPane.YES_OPTION) return;
            }
            generation++;
            dispose();
            new LoginFrame().setVisible(true);
        });

        side.add(welcome);
        side.add(Box.createVerticalStrut(10));
        side.add(turnLabel);
        side.add(Box.createVerticalStrut(10));
        side.add(dicePanel);
        side.add(Box.createVerticalStrut(8));
        side.add(rollBtn);
        side.add(Box.createVerticalStrut(10));
        side.add(scroll);
        side.add(Box.createVerticalStrut(10));
        side.add(buttons);
        return side;
    }

    // ------------------------------------------------------------------ game setup

    private boolean showSetupDialog(boolean firstTime) {
        JComboBox<String> count = new JComboBox<>(new String[]{"2 Players", "3 Players", "4 Players"});
        JComboBox<String> mode = new JComboBox<>(new String[]{"Play against Computer", "Local Multiplayer (same PC)"});
        JPanel p = new JPanel(new GridLayout(0, 1, 5, 5));
        p.add(new JLabel("Number of players:"));
        p.add(count);
        p.add(new JLabel("Game mode:"));
        p.add(mode);
        Object[] options = firstTime ? new Object[]{"Start Game", "Back"} : new Object[]{"Start Game", "Cancel"};
        int r = JOptionPane.showOptionDialog(this, p, "New Game", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (r != 0) return false;
        startNewGame(count.getSelectedIndex() + 2, mode.getSelectedIndex() == 0);
        return true;
    }

    private void startNewGame(int n, boolean vsComputer) {
        generation++;
        int[] colors = (n == 2) ? new int[]{0, 2} : (n == 3) ? new int[]{0, 1, 2} : new int[]{0, 1, 2, 3};
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String name;
            boolean comp = false;
            if (i == 0) name = user.getUsername();
            else if (vsComputer) { name = "Computer " + i; comp = true; }
            else name = "Player " + (i + 1);
            players.add(new Player(name, colors[i], comp));
        }
        game = new GameLogic(players);
        board.setGame(game);
        log.setText("");
        log("New game started with " + n + " players.");
        log("Roll a 6 to bring a token out.");
        startTurn();
    }

    // ------------------------------------------------------------------ turn flow

    private void startTurn() {
        locked = false;
        board.setMovable(new ArrayList<>());
        Player p = game.getCurrentPlayer();
        turnLabel.setText("Turn: " + p.getName() + " (" + Player.COLOR_NAMES[p.getColorIndex()] + ")");
        turnLabel.setForeground(BoardPanel.COLORS[p.getColorIndex()].darker());
        if (p.isComputer()) {
            rollBtn.setEnabled(false);
            later(900, this::animateRoll);
        } else {
            rollBtn.setEnabled(true);
        }
        board.repaint();
    }

    /** Dice "rolling" animation using a javax.swing.Timer, then the real roll happens. */
    private void animateRoll() {
        rollBtn.setEnabled(false);
        final int id = generation;
        final int[] frames = {0};
        Timer t = new Timer(70, null);
        t.addActionListener(e -> {
            if (id != generation) { t.stop(); return; }
            dicePanel.setValue(rnd.nextInt(6) + 1);
            if (++frames[0] >= 8) {
                t.stop();
                dicePanel.setValue(game.rollDice());
                afterRoll();
            }
        });
        t.start();
    }

    private void afterRoll() {
        Player p = game.getCurrentPlayer();
        log(p.getName() + " rolled a " + game.getDice() + ".");
        List<Integer> moves = game.getMovableTokens();
        if (moves.isEmpty()) {
            log("   No valid move.");
            later(900, () -> {
                game.skipTurn();
                startTurn();
            });
        } else if (p.isComputer()) {
            board.setMovable(moves);
            later(800, () -> doMove(game.suggestMove()));
        } else if (moves.size() == 1) {
            locked = true;
            board.setMovable(moves);
            later(500, () -> doMove(moves.get(0)));
        } else {
            board.setMovable(moves);
            log("   Click a highlighted token to move it.");
        }
    }

    private void onTokenClicked(int token) {
        if (locked || game.isGameOver() || !game.isRolled() || game.getCurrentPlayer().isComputer()) return;
        if (game.canMove(token)) doMove(token);
    }

    private void doMove(int token) {
        if (!game.isRolled()) return;
        String msg = game.moveToken(token);
        log(msg);
        board.setMovable(new ArrayList<>());
        board.repaint();
        if (game.isGameOver()) onWin();
        else startTurn();
    }

    private void onWin() {
        Player w = game.getWinner();
        rollBtn.setEnabled(false);
        turnLabel.setText("Game over: " + w.getName() + " won!");
        boolean userWon = (w == game.getPlayers().get(0));

        if (user.isGuest()) {
            board.repaint();
            JOptionPane.showMessageDialog(this, w.getName()
                    + " wins the game!\nGuest games are not saved to the leaderboard or history.");
            return;
        }

        // FILE HANDLING: update scores.txt and append a line to history.txt
        scores.recordResult(user.getUsername(), userWon);
        StringBuilder names = new StringBuilder();
        for (Player p : game.getPlayers()) names.append(p.getName()).append(" ");
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        scores.addHistory(time + " | Winner: " + w.getName() + " | Players: " + names.toString().trim()
                + " | Dice rolls: " + game.getTurns());

        board.repaint();
        JOptionPane.showMessageDialog(this, w.getName() + " wins the game!\nResult saved to data/scores.txt and data/history.txt");
    }

    /** Runs a task after a delay, but only if no new game was started meanwhile. */
    private void later(int ms, Runnable r) {
        final int id = generation;
        Timer t = new Timer(ms, e -> {
            if (id == generation) r.run();
        });
        t.setRepeats(false);
        t.start();
    }

    private void log(String s) {
        log.append(s + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    // ------------------------------------------------------------------ file handling: save / load / stats

    private File saveFile() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "savegame_" + user.getUsername() + ".dat");
    }

    /** FILE HANDLING #4 - Object serialization: the whole game state is written to a binary file. */
    private void saveGame() {
        if (game.isGameOver() || !rollBtn.isEnabled()) {
            JOptionPane.showMessageDialog(this, "You can save only on your turn, before rolling the dice.");
            return;
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(saveFile()))) {
            out.writeObject(game);
            JOptionPane.showMessageDialog(this, "Game saved to " + saveFile().getPath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void loadGame() {
        File f = saveFile();
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "No saved game found for " + user.getUsername());
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            GameLogic loaded = (GameLogic) in.readObject();
            generation++;
            game = loaded;
            board.setGame(game);
            log.setText("");
            log("Saved game loaded.");
            startTurn();
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Could not load: " + e.getMessage());
        }
    }

    private void showLeaderboard() {
        List<String[]> rows = scores.getLeaderboard();
        String[][] data = rows.toArray(new String[0][]);
        JTable table = new JTable(data, new String[]{"Rank", "Player", "Games", "Wins", "Win %"});
        table.setEnabled(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(380, 200));
        JOptionPane.showMessageDialog(this, sp, "Leaderboard (from data/scores.txt)", JOptionPane.PLAIN_MESSAGE);
    }

    private void showHistory() {
        List<String> lines = scores.readHistory(15);
        JTextArea area = new JTextArea(lines.isEmpty() ? "No games played yet." : String.join("\n", lines));
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(560, 220));
        JOptionPane.showMessageDialog(this, sp, "Game History (from data/history.txt)", JOptionPane.PLAIN_MESSAGE);
    }
}
