import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Quest 42: Trace It, and its challenge. Written by hand (teacher/spring/tests). No Yours on this one.
 * The answers are in my/trace42.txt. The checker works each one out itself, on the student's own my/level.txt, with its
 * own copy of src/mine/Reach.java's methods, so editing Reach.java changes nothing here.
 */
public class Quest42Test extends ClassCheck {
    static int calls;
    static List<String> marked = new ArrayList<>();

    static boolean canReach(String[][] map, int row, int col) {
        calls++;
        if (row < 0 || row >= map.length || col < 0 || col >= map[0].length) return false;
        String tile = map[row][col];
        if (tile.equals("+")) return true;
        if (tile.equals("#") || tile.equals("v")) return false;
        map[row][col] = "v";
        marked.add(row + "," + col);
        return canReach(map, row - 1, col) || canReach(map, row, col + 1) || canReach(map, row + 1, col) || canReach(map, row, col - 1);
    }
    static int digits(int n) { return n < 10 ? 1 : 1 + digits(n / 10); }
    static String fold(String s) { return s.length() <= 1 ? s : s.substring(s.length() - 1) + fold(s.substring(1, s.length() - 1)) + s.substring(0, 1); }

    /** The answer written after a label in my/trace42.txt, or null. */
    static String answer(String label) {
        try {
            for (String l : Files.readAllLines(Path.of("my", "trace42.txt"))) {
                String t = l.trim();
                if (t.startsWith(label)) { String v = t.substring(label.length()).trim(); return v.isEmpty() ? null : v; }
            }
        } catch (Exception e) { /* no file */ }
        return null;
    }

    static String[] level() throws Fail {
        List<String> rows = new ArrayList<>();
        try { for (String l : Files.readAllLines(Path.of("my", "level.txt"))) { String t = l.trim(); if (!t.isEmpty() && !t.startsWith("//")) rows.add(t); } }
        catch (Exception e) { throw new Fail("there is no my/level.txt"); }
        return rows.toArray(new String[0]);
    }

    static void trace() throws Fail {
        String[] rows = level();
        String[][] map = new String[rows.length][rows[0].length()];
        int sr = -1, sc = -1;
        for (int r = 0; r < rows.length; r++) for (int c = 0; c < rows[0].length(); c++) { map[r][c] = rows[r].substring(c, c + 1); if (map[r][c].equals("@")) { sr = r; sc = c; } }
        must(sr >= 0, "your level has no @");
        calls = 0; marked.clear();
        reachable = canReach(map, sr, sc);
        start = sr + "," + sc;
    }
    static boolean reachable;
    static String start;

    public static void run(Check c) {
        c.begin("Quest 42: Trace It");
        if (answer("reachable:") == null && answer("calls:") == null && answer("third:") == null && answer("digits(40712):") == null && answer("fold(\"crawl\"):") == null) { c.skip("all checks", 5, "not started: my/trace42.txt has no answers yet"); } else {
            row(c, "reachable: Reach.canReach from your @ on your level", 1, () -> { trace(); expect(answer("reachable:"), reachable ? "yes" : "no", "reachable:"); });
            row(c, "calls: how many calls that one canReach made in all", 1, () -> { trace(); expect(answer("calls:"), String.valueOf(calls), "calls:"); });
            row(c, "third: the third square it marked v, as row,col", 1, () -> { trace(); must(marked.size() >= 3, "on your level canReach marks fewer than 3 squares. Give your level more room."); expect(answer("third:") == null ? null : answer("third:").replace(" ", ""), marked.get(2), "third:"); });
            row(c, "digits(40712)", 1, () -> expect(answer("digits(40712):"), String.valueOf(digits(40712)), "digits(40712):"));
            row(c, "fold(\"crawl\")", 1, () -> { String a = answer("fold(\"crawl\"):"); expect(a == null ? null : a.replace("\"", ""), fold("crawl"), "fold(\"crawl\"):"); });
        }
        c.begin("Quest 42 challenge: The Middles");
        if (answer("search(45):") == null) { c.skip("all checks", 0, "not started"); } else {
            row(c, "search(45): the middle values search checks, in order", 0, () -> expect(answer("search(45):").replaceAll("[,\\s]+", " "), "16 56 23 38", "search(45):"));
        }
    }
}
