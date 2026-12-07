import java.io.*;
import java.util.*;

/**
 * FILE HANDLING #2 and #3 - Scores and game history.
 *
 * data/scores.txt   : username,gamesPlayed,wins   (READ -> MODIFY -> WRITE back)
 * data/history.txt  : one line per finished game  (APPEND mode)
 */
public class ScoreManager {
    private static final File DATA_DIR = new File("data");
    private static final File SCORE_FILE = new File(DATA_DIR, "scores.txt");
    private static final File HISTORY_FILE = new File(DATA_DIR, "history.txt");

    public ScoreManager() {
        if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
    }

    /** Update the logged-in user's statistics after a game. */
    public void recordResult(String username, boolean won) {
        Map<String, int[]> map = readScores();          // 1. read whole file
        int[] s = map.getOrDefault(username, new int[]{0, 0});
        s[0]++;                                         // 2. modify
        if (won) s[1]++;
        map.put(username, s);
        writeScores(map);                               // 3. write it back
    }

    /** Returns rows of {player, games, wins, win%} sorted by wins. */
    public List<String[]> getLeaderboard() {
        Map<String, int[]> map = readScores();
        List<Map.Entry<String, int[]>> list = new ArrayList<>(map.entrySet());
        list.sort((a, b) -> b.getValue()[1] - a.getValue()[1]);
        List<String[]> rows = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<String, int[]> e : list) {
            int g = e.getValue()[0], w = e.getValue()[1];
            int pct = g == 0 ? 0 : (w * 100 / g);
            rows.add(new String[]{String.valueOf(rank++), e.getKey(),
                    String.valueOf(g), String.valueOf(w), pct + "%"});
        }
        return rows;
    }

    /** Append one line to the history file (FileWriter in append mode). */
    public void addHistory(String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Could not write history: " + e.getMessage());
        }
    }

    /** Read the last 'max' lines of the history file. */
    public List<String> readHistory(int max) {
        List<String> all = new ArrayList<>();
        if (!HISTORY_FILE.exists()) return all;
        try (BufferedReader br = new BufferedReader(new FileReader(HISTORY_FILE))) {
            String line;
            while ((line = br.readLine()) != null) all.add(line);
        } catch (IOException e) {
            System.out.println("Could not read history: " + e.getMessage());
        }
        int from = Math.max(0, all.size() - max);
        return all.subList(from, all.size());
    }

    private Map<String, int[]> readScores() {
        Map<String, int[]> map = new LinkedHashMap<>();
        if (!SCORE_FILE.exists()) return map;
        try (BufferedReader br = new BufferedReader(new FileReader(SCORE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length == 3)
                    map.put(p[0], new int[]{Integer.parseInt(p[1]), Integer.parseInt(p[2])});
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read scores: " + e.getMessage());
        }
        return map;
    }

    private void writeScores(Map<String, int[]> map) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SCORE_FILE))) {
            for (Map.Entry<String, int[]> e : map.entrySet())
                pw.println(e.getKey() + "," + e.getValue()[0] + "," + e.getValue()[1]);
        } catch (IOException e) {
            System.out.println("Could not write scores: " + e.getMessage());
        }
    }
}
