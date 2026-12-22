/** Quest 39: Row by Row, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest39Test extends ClassCheck {
    static final String[] A = { "########", "#@$.M.$#", "#.##M#.#", "#$$.M.M#", "#.$..B+#", "########" };
    static final String[] B = { "######", "#@..M#", "#.MM.#", "#$..+#", "######" };

    static Object level(String[] rows, String name) throws Fail { Object l = make(need("Level"), arg(rows)); name(l, name); return l; }

    public static void run(Check c) {
        c.begin("Quest 39: Row by Row");
        Class<?> k = find("Level");
        if (!started("mine/Level") || !(hasMethod(k, "goldPerRow") || hasMethod(k, "busiestColumn"))) { c.skip("all checks", 6, "not started"); } else {
            row(c, "goldPerRow() has one count for each row", 1, () -> {
                Object l = level(A, "the six-row level");
                Object g = call(l, "goldPerRow");
                must(g instanceof int[], "goldPerRow must return an int[]");
                expect(show(g), show(new int[] { 0, 2, 0, 2, 1, 0 }), label(l) + ".goldPerRow()");
            });
            row(c, "goldPerRow() on another level, gold in the last inside row", 1, () -> { Object l = level(B, "the five-row level"); expect(show(call(l, "goldPerRow")), show(new int[] { 0, 0, 0, 1, 0 }), label(l) + ".goldPerRow()"); });
            row(c, "busiestColumn(): the column with the most M", 1, () -> { Object l = level(A, "the six-row level"); expect(num(l, "busiestColumn"), 4, label(l) + ".busiestColumn()"); });
            row(c, "busiestColumn() on a tie: the leftmost", 1, () -> { Object l = level(B, "the five-row level"); expect(num(l, "busiestColumn"), 2, label(l) + ".busiestColumn()"); });
            row(c, "Yours: yourQuestion() is a question about a level, at most 80 characters", 1, () -> {
                String q = strS(need("Level"), "yourQuestion");
                must(q != null && q.trim().endsWith("?") && q.length() <= 80 && q.length() >= 10, "Level.yourQuestion() gave " + show(q) + ". A question, ending in ?, at most 80 characters.");
            });
            row(c, "Yours: yourAnswer() works it out: two different levels, two different answers", 1, () -> {
                String a = str(level(A, "the six-row level"), "yourAnswer"), b = str(level(B, "the five-row level"), "yourAnswer");
                must(a != null && !a.isEmpty() && a.length() <= 80, "yourAnswer() on the six-row level gave " + show(a) + ". At most 80 characters.");
                must(b != null && !a.equals(b), "yourAnswer() gave " + show(a) + " on both levels. Work the answer out from the tiles.");
            });
        }
        c.begin("Quest 39 challenge: Walls in Each Column");
        if (!hasMethod(k, "wallsPerColumn")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "wallsPerColumn() counts # in each column", 0, () -> { Object l = level(B, "the five-row level"); expect(show(call(l, "wallsPerColumn")), show(new int[] { 5, 2, 2, 2, 2, 5 }), label(l) + ".wallsPerColumn()"); });
        }
    }
}
