/** Quest 37: Count and Find, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest37Test extends ClassCheck {
    static final String[] MAP = { "########", "#@.M..$#", "#.##M#.#", "#$..N.M#", "#*#..B+#", "########" };
    static final String[] TINY = { "#####", "#.M.#", "#M.M#", "#####" };

    static Object level(String[] rows) throws Fail { Object l = make(need("Level"), arg(rows)); name(l, rows == MAP ? "the six-row level" : "the four-row level"); return l; }

    public static void run(Check c) {
        c.begin("Quest 37: Count and Find");
        Class<?> k = find("Level");
        if (!started("mine/Level") || !(hasMethod(k, "countTiles") || hasMethod(k, "findRow") || hasMethod(k, "column"))) { c.skip("all checks", 6, "not started"); } else {
            row(c, "countTiles(tile) counts every copy", 1, () -> {
                Object l = level(MAP);
                expect(num(l, "countTiles", "M"), 3, label(l) + ".countTiles(\"M\")");
                expect(num(l, "countTiles", "#"), 28, label(l) + ".countTiles(\"#\")");
                expect(num(l, "countTiles", "X"), 0, label(l) + ".countTiles(\"X\")");
            });
            row(c, "findRow and findCol: the first copy, row by row", 1, () -> {
                Object l = level(MAP);
                expect(num(l, "findRow", "M"), 1, label(l) + ".findRow(\"M\")"); expect(num(l, "findCol", "M"), 3, label(l) + ".findCol(\"M\")");
                expect(num(l, "findRow", "$"), 1, label(l) + ".findRow(\"$\")"); expect(num(l, "findCol", "$"), 6, label(l) + ".findCol(\"$\")");
            });
            row(c, "findRow and findCol give -1 for a tile that is not there", 1, () -> { Object l = level(TINY); expect(num(l, "findRow", "@"), -1, label(l) + ".findRow(\"@\")"); expect(num(l, "findCol", "@"), -1, label(l) + ".findCol(\"@\")"); });
            row(c, "column(col) reads one column, top to bottom", 1, () -> {
                Object l = level(MAP);
                expect(str(l, "column", 1), "#@.$*#", label(l) + ".column(1)");
                expect(str(l, "column", 6), "#$.M+#", label(l) + ".column(6)");
            });
            row(c, "Yours: minimapRow(row) is one character a square, with walls and floor redrawn", 1, () -> {
                Object l = level(MAP);
                for (int r = 0; r < MAP.length; r++) {
                    String m = str(l, "minimapRow", r);
                    must(m != null && m.length() == MAP[r].length(), label(l) + ".minimapRow(" + r + ") gave " + show(m) + ". One character for each of the " + MAP[r].length() + " squares.");
                    for (int cc = 0; cc < m.length(); cc++) {
                        String t = MAP[r].substring(cc, cc + 1), d = m.substring(cc, cc + 1);
                        if (t.equals("#") || t.equals(".")) must(!d.equals(t), "minimapRow(" + r + ") draws a " + show(t) + " as itself. Redraw walls and floor.");
                    }
                }
            });
            row(c, "Yours: each kind of tile gets its own character, the same one everywhere", 1, () -> {
                Object l = level(MAP);
                java.util.Map<String, String> drawn = new java.util.HashMap<>();
                for (int r = 0; r < MAP.length; r++) {
                    String m = str(l, "minimapRow", r);
                    for (int cc = 0; cc < m.length(); cc++) {
                        String t = MAP[r].substring(cc, cc + 1), d = m.substring(cc, cc + 1);
                        if (drawn.containsKey(t)) must(drawn.get(t).equals(d), show(t) + " is drawn as " + show(drawn.get(t)) + " in one place and " + show(d) + " in another");
                        drawn.put(t, d);
                    }
                }
                must(new java.util.HashSet<>(drawn.values()).size() == drawn.size(), "two different tiles are drawn with the same character: " + drawn);
            });
        }
        c.begin("Quest 37 challenge: Column by Column");
        if (!hasMethod(k, "firstInColumn")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "firstInColumn(tile): the leftmost column that has it", 0, () -> {
                Object l = level(MAP);
                expect(num(l, "firstInColumn", "M"), 3, label(l) + ".firstInColumn(\"M\")");
                expect(num(l, "firstInColumn", "$"), 1, label(l) + ".firstInColumn(\"$\")");
                expect(num(l, "firstInColumn", "X"), -1, label(l) + ".firstInColumn(\"X\")");
            });
        }
    }
}
