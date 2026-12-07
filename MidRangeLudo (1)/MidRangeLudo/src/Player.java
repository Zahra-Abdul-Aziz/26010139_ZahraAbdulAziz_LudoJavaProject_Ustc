import java.io.Serializable;

/**
 * One player of the game. Implements Serializable so a whole game
 * can be saved to a file and loaded again (object serialization).
 */
public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String[] COLOR_NAMES = {"Red", "Green", "Yellow", "Blue"};

    private final String name;
    private final int colorIndex;      // 0=Red 1=Green 2=Yellow 3=Blue
    private final boolean computer;
    /** -1 = in yard, 0..50 = on main track, 51..55 = home column, 56 = reached home */
    private final int[] pos = {-1, -1, -1, -1};

    public Player(String name, int colorIndex, boolean computer) {
        this.name = name;
        this.colorIndex = colorIndex;
        this.computer = computer;
    }

    public String getName() { return name; }
    public int getColorIndex() { return colorIndex; }
    public boolean isComputer() { return computer; }
    public int getPos(int token) { return pos[token]; }
    public void setPos(int token, int value) { pos[token] = value; }

    public boolean hasWon() {
        for (int p : pos) if (p != GameLogic.HOME) return false;
        return true;
    }

    public int tokensAtHome() {
        int c = 0;
        for (int p : pos) if (p == GameLogic.HOME) c++;
        return c;
    }
}
