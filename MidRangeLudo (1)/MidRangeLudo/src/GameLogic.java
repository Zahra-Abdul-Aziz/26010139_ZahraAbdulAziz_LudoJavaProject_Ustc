import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * All the RULES of Ludo are here (no GUI code), which keeps the project
 * well-structured: GameLogic = model, BoardPanel/GameFrame = view/controller.
 *
 * Rules implemented:
 *  1. A token leaves the yard only on a 6.
 *  2. Rolling a 6, capturing an opponent, or reaching home gives another turn.
 *  3. Landing on a single opponent token (not on a safe square) sends it back to the yard.
 *  4. Start squares and star squares are SAFE.
 *  5. A token needs an exact roll to reach home (position 56).
 *  6. First player to bring all 4 tokens home wins.
 */
public class GameLogic implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int TRACK_LENGTH = 52;
    public static final int HOME = 56;

    private final List<Player> players;
    private final Random rnd = new Random();
    private int current = 0;
    private int dice = 0;
    private boolean rolled = false;
    private Player winner = null;
    private int turns = 0;

    public GameLogic(List<Player> players) {
        this.players = players;
    }

    public List<Player> getPlayers() { return players; }
    public Player getCurrentPlayer() { return players.get(current); }
    public int getDice() { return dice; }
    public boolean isRolled() { return rolled; }
    public boolean isGameOver() { return winner != null; }
    public Player getWinner() { return winner; }
    public int getTurns() { return turns; }

    public int rollDice() {
        if (rolled || winner != null) return dice;
        dice = rnd.nextInt(6) + 1;
        rolled = true;
        turns++;
        return dice;
    }

    /** Index of the square on the 52-square main track for a relative position. */
    public static int absolute(Player p, int pos) {
        return (p.getColorIndex() * 13 + pos) % TRACK_LENGTH;
    }

    /** Safe squares: the 4 start squares and the 4 star squares. */
    public static boolean isSafe(int abs) {
        return abs % 13 == 0 || abs % 13 == 8;
    }

    public boolean canMove(int token) {
        if (!rolled || winner != null) return false;
        int p = getCurrentPlayer().getPos(token);
        if (p == HOME) return false;
        if (p == -1) return dice == 6;
        return p + dice <= HOME;
    }

    public List<Integer> getMovableTokens() {
        List<Integer> list = new ArrayList<>();
        for (int t = 0; t < 4; t++) if (canMove(t)) list.add(t);
        return list;
    }

    /** Moves a token and returns a message describing what happened. */
    public String moveToken(int token) {
        if (!canMove(token)) return "";
        Player p = getCurrentPlayer();
        int old = p.getPos(token);
        int np = (old == -1) ? 0 : old + dice;
        p.setPos(token, np);

        boolean extra = (dice == 6);
        StringBuilder msg = new StringBuilder(p.getName() + " moved token " + (token + 1) + ".");

        if (np <= 50) {
            int abs = absolute(p, np);
            if (!isSafe(abs)) {
                for (Player other : players) {
                    if (other == p) continue;
                    for (int i = 0; i < 4; i++) {
                        int op = other.getPos(i);
                        if (op >= 0 && op <= 50 && absolute(other, op) == abs) {
                            other.setPos(i, -1);
                            extra = true;
                            msg.append(" Captured ").append(other.getName()).append("'s token!");
                        }
                    }
                }
            }
        }
        if (np == HOME) {
            extra = true;
            msg.append(" Token reached HOME!");
        }
        if (p.hasWon()) {
            winner = p;
            rolled = false;
            return msg.append(" ").append(p.getName()).append(" WINS!").toString();
        }
        rolled = false;
        if (extra) msg.append(" Roll again.");
        else nextPlayer();
        return msg.toString();
    }

    /** Called when the player rolled but has no legal move. */
    public void skipTurn() {
        rolled = false;
        nextPlayer();
    }

    private void nextPlayer() {
        current = (current + 1) % players.size();
    }

    /** Simple computer AI: capture > reach home > leave yard > move the front-most token. */
    public int suggestMove() {
        Player p = getCurrentPlayer();
        List<Integer> moves = getMovableTokens();
        int best = moves.get(0), bestScore = -1;
        for (int t : moves) {
            int old = p.getPos(t);
            int np = (old == -1) ? 0 : old + dice;
            int score = np;                       // prefer the token that is furthest ahead
            if (np == HOME) score += 500;
            if (old == -1) score += 200;
            if (np <= 50 && !isSafe(absolute(p, np)) && capturesAt(p, absolute(p, np))) score += 1000;
            if (score > bestScore) { bestScore = score; best = t; }
        }
        return best;
    }

    private boolean capturesAt(Player me, int abs) {
        for (Player o : players) {
            if (o == me) continue;
            for (int i = 0; i < 4; i++) {
                int op = o.getPos(i);
                if (op >= 0 && op <= 50 && absolute(o, op) == abs) return true;
            }
        }
        return false;
    }
}
