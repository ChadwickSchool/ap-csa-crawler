/** Quest 38: Neighbors, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest38Test extends ClassCheck {
    static final String[] MAP = { "M#M#", "#MM.", "B.M#", ".##M" };
    static final String[] OPEN = { "#########", "#.......#", "#.#####.#", "#.#...#.#", "#.......#", "#########" };

    static Object level(String[] rows, String name) throws Fail { Object l = make(need("Level"), arg(rows)); name(l, name); return l; }

    public static void run(Check c) {
        c.begin("Quest 38: Neighbors");
        Class<?> k = find("Level");
        if (!started("mine/Level") || !hasMethod(k, "monstersAround")) { c.skip("all checks", 6, "not started"); } else {
            row(c, "monstersAround in the middle counts all eight sides, M and B", 1, () -> {
                Object l = level(MAP, "the four-by-four level");
                expect(num(l, "monstersAround", 1, 1), 5, label(l) + ".monstersAround(1, 1)");
                expect(num(l, "monstersAround", 2, 2), 3, label(l) + ".monstersAround(2, 2)");
            });
            row(c, "it never counts the square itself", 1, () -> { Object l = level(MAP, "the four-by-four level"); expect(num(l, "monstersAround", 1, 2), 3, label(l) + ".monstersAround(1, 2)"); });
            row(c, "corners and edges count only what is inside, and never crash", 1, () -> {
                Object l = level(MAP, "the four-by-four level");
                expect(num(l, "monstersAround", 0, 0), 1, label(l) + ".monstersAround(0, 0)");
                expect(num(l, "monstersAround", 3, 3), 1, label(l) + ".monstersAround(3, 3)");
                expect(num(l, "monstersAround", 0, 3), 2, label(l) + ".monstersAround(0, 3)");
                expect(num(l, "monstersAround", 3, 0), 1, label(l) + ".monstersAround(3, 0)");
            });
            row(c, "a level with no monsters gives 0 everywhere", 1, () -> {
                Object l = level(OPEN, "a level with no monsters");
                for (int r = 0; r < OPEN.length; r++) for (int cc = 0; cc < OPEN[0].length(); cc++) expect(num(l, "monstersAround", r, cc), 0, label(l) + ".monstersAround(" + r + ", " + cc + ")");
            });
            row(c, "Yours: isTrap never on a wall, and safe on every square, edges included", 1, () -> {
                for (String[] m : new String[][] { MAP, OPEN }) {
                    Object l = level(m, m == MAP ? "the four-by-four level" : "the open level");
                    for (int r = 0; r < m.length; r++) for (int cc = 0; cc < m[0].length(); cc++) {
                        boolean t = bool(l, "isTrap", r, cc);
                        if (m[r].substring(cc, cc + 1).equals("#")) must(!t, label(l) + ".isTrap(" + r + ", " + cc + ") is true on a wall");
                    }
                }
            });
            row(c, "Yours: your rule looks at the neighbors: some floor squares are traps and some are not", 1, () -> {
                boolean yes = false, no = false;
                for (String[] m : new String[][] { MAP, OPEN }) {
                    Object l = level(m, "a test level");
                    for (int r = 0; r < m.length; r++) for (int cc = 0; cc < m[0].length(); cc++) if (m[r].substring(cc, cc + 1).equals(".")) { if (bool(l, "isTrap", r, cc)) yes = true; else no = true; }
                }
                must(yes && no, "on the two test levels isTrap is " + (yes ? "true" : "false") + " on every floor square. Your rule should depend on what is around.");
            });
        }
        c.begin("Quest 38 challenge: Walls Around");
        if (!hasMethod(k, "wallsAround")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "wallsAround counts up, down, left and right only", 0, () -> {
                Object l = level(OPEN, "the open level");
                expect(num(l, "wallsAround", 1, 1), 2, label(l) + ".wallsAround(1, 1)");
                expect(num(l, "wallsAround", 3, 4), 1, label(l) + ".wallsAround(3, 4)");
                expect(num(l, "wallsAround", 0, 0), 4, label(l) + ".wallsAround(0, 0), the corner, where off the edge counts as a wall");
            });
        }
    }
}
