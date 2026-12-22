import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Quest 40: Load It, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest40Test extends ClassCheck {
    static final String TILES = "#.@M$+N*B";

    static String temp(String text) throws Exception { Path p = Files.createTempFile("level", ".txt"); Files.writeString(p, text); p.toFile().deleteOnExit(); return p.toString(); }
    static Object load(String path) throws Fail { Object l = objS(need("Level"), "load", path); must(l != null, "Level.load gave null"); return l; }
    static String rows(Object l) throws Fail { String s = ""; for (int r = 0; r < num(l, "getRows"); r++) { s += r > 0 ? "/" : ""; for (int c = 0; c < num(l, "getCols"); c++) s += str(l, "tileAt", r, c); } return s; }

    public static void run(Check c) {
        c.begin("Quest 40: Load It");
        Class<?> k = find("Level");
        if (!started("mine/Level") || !hasMethod(k, "load")) { c.skip("all checks", 6, "not started"); } else {
            row(c, "Level.load(path) reads a level file, row by row", 1, () -> {
                String p = temp("#####\n#@.M#\n#$.+#\n#####\n");
                expect(rows(load(p)), "#####/#@.M#/#$.+#/#####", "Level.load on a file of four rows, the tiles row by row");
            });
            row(c, "it skips // comment lines and blank lines", 1, () -> {
                String p = temp("// my level\n\n#####\n// a note in the middle\n#@.+#\n#####\n\n");
                expect(rows(load(p)), "#####/#@.+#/#####", "Level.load on a file with comments and blank lines");
            });
            row(c, "one row is a level too", 1, () -> { String p = temp("#@+#\n"); expect(rows(load(p)), "#@+#", "Level.load on a one-row file"); });
            row(c, "load uses new Scanner(new File(path)) and declares throws FileNotFoundException", 1, () -> {
                String b = code("mine/Level");
                must(b.matches("(?s).*new\\s+Scanner\\s*\\(\\s*new\\s+File\\s*\\(.*"), "load should read with  new Scanner(new File(path))");
                must(b.matches("(?s).*static\\s+Level\\s+load\\s*\\(\\s*String\\s+\\w+\\s*\\)\\s*throws\\s+FileNotFoundException.*"), "the header should be  public static Level load(String path) throws FileNotFoundException");
            });
            row(c, "Yours: my/level.txt has a comment line that names each tile it uses", 1, () -> {
                List<String> lines = Files.readAllLines(Path.of("my", "level.txt"));
                String comments = "", used = "";
                for (String l : lines) { String t = l.trim(); if (t.startsWith("//")) comments += t.substring(2) + "\n"; else for (int i = 0; i < t.length(); i++) if (!used.contains(t.substring(i, i + 1))) used += t.substring(i, i + 1); }
                for (int i = 0; i < used.length(); i++) {
                    String tile = used.substring(i, i + 1);
                    must(java.util.regex.Pattern.compile("(^|\\s)" + java.util.regex.Pattern.quote(tile) + "\\s+\\S").matcher(comments).find(), "no comment line in my/level.txt says what " + show(tile) + " is, as in  // " + tile + " wall");
                }
            });
            row(c, "Yours: Level.load(\"my/level.txt\") passes the game's level check", 1, () -> {
                Object l = load("my/level.txt");
                int rowsN = num(l, "getRows"), cols = num(l, "getCols"), at = 0, doors = 0, bosses = 0;
                for (int r = 0; r < rowsN; r++) for (int cc = 0; cc < cols; cc++) {
                    String t = str(l, "tileAt", r, cc);
                    must(TILES.contains(t), "your level has " + show(t) + " at row " + r + ", column " + cc + ", which is not a tile");
                    if (t.equals("@")) at++; if (t.equals("+")) doors++; if (t.equals("B")) bosses++;
                }
                must(at == 1, "your level has " + at + " @. Exactly one."); must(doors >= 1, "your level has no + door"); must(bosses <= 1, "your level has " + bosses + " B. At most one.");
            });
        }
        c.begin("Quest 40 challenge: Every Line");
        if (!hasMethod(k, "countLines")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "countLines(path) counts every line, comments too", 0, () -> { String p = temp("// one\n#####\n#@+.#\n// four\n#####\n"); expect(numS(need("Level"), "countLines", p), 5, "Level.countLines on a five-line file"); });
        }
    }
}
