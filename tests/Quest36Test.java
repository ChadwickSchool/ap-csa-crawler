import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Quest 36: The Level in 2D, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest36Test extends ClassCheck {
    static final String[] SMALL = { "#####", "#@.M#", "#$.+#" };

    static Object level(String[] rows) throws Fail { Object l = make(need("Level"), arg(rows)); name(l, "new Level(" + show(rows) + ")"); return l; }

    /** The rows of my/level.txt, without comments and blank lines. */
    static String[] mine() throws Fail {
        List<String> rows = new ArrayList<>();
        try { for (String l : Files.readAllLines(Path.of("my", "level.txt"))) { String t = l.trim(); if (!t.isEmpty() && !t.startsWith("//")) rows.add(t); } }
        catch (Exception e) { throw new Fail("there is no my/level.txt"); }
        must(!rows.isEmpty(), "my/level.txt has no rows");
        return rows.toArray(new String[0]);
    }

    public static void run(Check c) {
        c.begin("Quest 36: The Level in 2D");
        Class<?> k = find("Level");
        if (!started("mine/Level")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "one private String[][]", 1, () -> {
                boolean grid = false;
                for (Field f : fields(need("Level"), false)) { must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private"); if (f.getType() == String[][].class) grid = true; }
                must(grid, "Level needs a private String[][] for the tiles");
            });
            row(c, "getRows() and getCols()", 1, () -> { Object l = level(SMALL); expect(num(l, "getRows"), 3, label(l) + ".getRows()"); expect(num(l, "getCols"), 5, label(l) + ".getCols()"); });
            row(c, "tileAt(row, col), row first, for every square", 1, () -> {
                Object l = level(SMALL);
                for (int r = 0; r < 3; r++) for (int cc = 0; cc < 5; cc++) expect(str(l, "tileAt", r, cc), SMALL[r].substring(cc, cc + 1), label(l) + ".tileAt(" + r + ", " + cc + ")");
            });
            row(c, "off the edge is a wall", 1, () -> {
                Object l = level(SMALL);
                int[][] off = { { -1, 2 }, { 3, 2 }, { 1, -1 }, { 1, 5 }, { -1, -1 }, { 9, 9 } };
                for (int[] p : off) expect(str(l, "tileAt", p[0], p[1]), "#", label(l) + ".tileAt(" + p[0] + ", " + p[1] + ")");
            });
            row(c, "setTile changes one square, and off the edge does nothing", 1, () -> {
                Object l = level(SMALL);
                call(l, "setTile", 1, 3, ".");
                expect(str(l, "tileAt", 1, 3), ".", "after setTile(1, 3, \".\"), tileAt(1, 3)");
                expect(str(l, "tileAt", 2, 3), "+", "and tileAt(2, 3)");
                call(l, "setTile", 5, 1, "M"); call(l, "setTile", 0, -2, "M");
                expect(num(l, "getRows"), 3, "after setTile off the edge, getRows()");
            });
            row(c, "Yours: your own my/level.txt, every square in place", 1, () -> {
                String[] rows = mine();
                Object l = level(rows);
                name(l, "your level");
                expect(num(l, "getRows"), rows.length, "your level's getRows()");
                for (int r = 0; r < rows.length; r++) for (int cc = 0; cc < rows[r].length(); cc++) expect(str(l, "tileAt", r, cc), rows[r].substring(cc, cc + 1), "your level's tileAt(" + r + ", " + cc + ")");
            });
            row(c, "Yours: setTile on your level's @ changes that square and no other", 1, () -> {
                String[] rows = mine();
                Object l = level(rows);
                int ar = -1, ac = -1;
                for (int r = 0; r < rows.length; r++) if (rows[r].contains("@")) { ar = r; ac = rows[r].indexOf("@"); }
                must(ar >= 0, "your level has no @");
                call(l, "setTile", ar, ac, ".");
                for (int r = 0; r < rows.length; r++) for (int cc = 0; cc < rows[r].length(); cc++) expect(str(l, "tileAt", r, cc), r == ar && cc == ac ? "." : rows[r].substring(cc, cc + 1), "after setTile(" + ar + ", " + ac + ", \".\") on your level, tileAt(" + r + ", " + cc + ")");
            });
        }
        c.begin("Quest 36 challenge: One Row as Text");
        if (!hasMethod(k, "rowText")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "rowText(row) gives that row back as one String", 0, () -> { Object l = level(SMALL); for (int r = 0; r < 3; r++) expect(str(l, "rowText", r), SMALL[r], label(l) + ".rowText(" + r + ")"); });
        }
    }
}
