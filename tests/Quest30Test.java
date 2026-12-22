/** Quest 30: Turn Order, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest30Test extends ClassCheck {

    static Object order(String... names) throws Fail { return make(need("TurnOrder"), arg(names)); }
    static String all(Object t) throws Fail { String s = ""; for (int i = 0; i < num(t, "size"); i++) s += (i > 0 ? " " : "") + str(t, "get", i); return s; }

    public static void run(Check c) {
        c.begin("Quest 30: Turn Order");
        if (!started("mine/TurnOrder")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "new TurnOrder({\"Rook\", \"Mote\", \"Ash\"}) keeps its own copy", 1, () -> {
                String[] names = { "Rook", "Mote", "Ash" };
                Object t = make(need("TurnOrder"), arg(names));
                expect(num(t, "size"), 3, "size()");
                names[0] = "Changed";
                expect(str(t, "get", 0), "Rook", "get(0) after the caller changed its own array");
            });
            row(c, "rotate(): the first goes to the end, the rest move up", 1, () -> {
                Object t = order("Rook", "Mote", "Ash", "Ivy");
                call(t, "rotate"); expect(all(t), "Mote Ash Ivy Rook", "after one rotate()");
                call(t, "rotate"); expect(all(t), "Ash Ivy Rook Mote", "after a second rotate()");
            });
            row(c, "rotate() on one name changes nothing", 1, () -> { Object t = order("Rook"); call(t, "rotate"); expect(all(t), "Rook", "after rotate() on one name"); });
            row(c, "reverse(), odd and even length", 1, () -> {
                Object t = order("Rook", "Mote", "Ash", "Ivy"); call(t, "reverse"); expect(all(t), "Ivy Ash Mote Rook", "four names reversed");
                Object u = order("Rook", "Mote", "Ash"); call(u, "reverse"); expect(all(u), "Ash Mote Rook", "three names reversed");
            });
            row(c, "swap(i, j)", 1, () -> {
                Object t = order("Rook", "Mote", "Ash", "Ivy"); call(t, "swap", 0, 3); expect(all(t), "Ivy Mote Ash Rook", "after swap(0, 3)");
                call(t, "swap", 2, 2); expect(all(t), "Ivy Mote Ash Rook", "then swap(2, 2)");
            });
            row(c, "Yours: firstMover(speeds) is always an index with the highest speed", 1, () -> {
                int[][] probes = { { 3, 7, 5 }, { 7, 7, 2 }, { 1, 1, 1, 1 }, { 4 }, { 2, 9, 9, 3, 9 } };
                for (int[] p : probes) {
                    int i = numS(need("TurnOrder"), "firstMover", arg(p));
                    int max = p[0]; for (int v : p) if (v > max) max = v;
                    must(i >= 0 && i < p.length && p[i] == max, "TurnOrder.firstMover(" + show(p) + ") gave " + i + ", which is not a highest speed");
                }
            });
            row(c, "Yours: a comment right above firstMover says how a tie is broken", 1, () -> {
                String src = source("mine/TurnOrder");
                int at = src.indexOf("static int firstMover");
                must(at >= 0, "there is no  public static int firstMover(int[] speeds)");
                String before = src.substring(0, at);
                String[] lines = before.split("\n");
                String last = lines.length >= 2 ? lines[lines.length - 2].trim() : "";
                must(last.startsWith("//") || last.endsWith("*/"), "the line right above firstMover is not a comment");
                must(last.toLowerCase().contains("tie"), "the comment above firstMover does not say what happens on a tie");
            });
        }
        c.begin("Quest 30 challenge: The Other Way Round");
        if (!hasMethod(find("TurnOrder"), "rotateBack")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "rotateBack(): the last comes to the front", 0, () -> { Object t = order("Rook", "Mote", "Ash", "Ivy"); call(t, "rotateBack"); expect(all(t), "Ivy Rook Mote Ash", "after rotateBack()"); });
            row(c, "rotate() then rotateBack() is where it started", 0, () -> { Object t = order("Rook", "Mote", "Ash"); call(t, "rotate"); call(t, "rotateBack"); expect(all(t), "Rook Mote Ash", "after rotate() and rotateBack()"); });
        }
    }
}
