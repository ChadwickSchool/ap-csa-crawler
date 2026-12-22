/** Quest 25: This Monster, That Monster, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest25Test extends ClassCheck {
    static final String FIVE = "public\\s+Monster\\s*\\(\\s*String\\s+(\\w+)\\s*,\\s*int\\s+(\\w+)\\s*,\\s*int\\s+(\\w+)\\s*,\\s*int\\s+(\\w+)\\s*,\\s*int\\s+(\\w+)\\s*\\)";

    public static void run(Check c) {
        c.begin("Quest 25: This Monster, That Monster");
        Class<?> m = find("Monster");
        String code = code("mine/Monster");
        java.util.regex.Matcher h = java.util.regex.Pattern.compile(FIVE).matcher(code);
        boolean renamed = h.find() && h.group(1).equals("name");
        if (!started("mine/Monster") || !(hasMethod(m, "isStrongerThan") || renamed)) { c.skip("all checks", 6, "not started"); } else {
            row(c, "the five-value constructor's parameters are name, health, attack, row and col", 1, () -> {
                java.util.regex.Matcher x = java.util.regex.Pattern.compile(FIVE).matcher(code);
                must(x.find(), "could not find  public Monster(String ..., int ..., int ..., int ..., int ...)");
                String got = x.group(1) + ", " + x.group(2) + ", " + x.group(3) + ", " + x.group(4) + ", " + x.group(5);
                must(got.equals("name, health, attack, row, col"), "the parameters are named " + got + ". Name them name, health, attack, row, col.");
            });
            row(c, "and every value still lands in its field", 1, () -> {
                Object g = make(need("Monster"), "Grub", 4, 2, 3, 5);
                expect(str(g, "getName"), "Grub", label(g) + ".getName()");
                expect(num(g, "getHealth"), 4, label(g) + ".getHealth()");
                expect(num(g, "getMaxHealth"), 4, label(g) + ".getMaxHealth()");
                expect(num(g, "getAttack"), 2, label(g) + ".getAttack()");
                expect(num(g, "getRow"), 3, label(g) + ".getRow()");
                expect(num(g, "getCol"), 5, label(g) + ".getCol()");
            });
            row(c, "isStrongerThan(Monster other) returns a boolean and changes neither monster", 1, () -> {
                Object a = make(need("Monster"), "Ogre", 9, 3, 1, 1), b = make(need("Monster"), "Grub", 4, 2, 3, 5);
                name(a, "ogre"); name(b, "grub");
                bool(a, "isStrongerThan", b);
                expect(num(a, "getHealth"), 9, "after ogre.isStrongerThan(grub), ogre.getHealth()");
                expect(num(b, "getHealth"), 4, "and grub.getHealth()");
                expect(num(b, "getAttack"), 2, "and grub.getAttack()");
            });
            row(c, "never both ways, and never stronger than its own twin", 1, () -> {
                for (int[] p : probes()) for (int[] q : probes()) {
                    Object a = make(need("Monster"), "A", p[0], p[1], 0, 0), b = make(need("Monster"), "B", q[0], q[1], 0, 1);
                    name(a, "a monster with health " + p[0] + " and attack " + p[1]); name(b, "a monster with health " + q[0] + " and attack " + q[1]);
                    boolean ab = bool(a, "isStrongerThan", b), ba = bool(b, "isStrongerThan", a);
                    must(!(ab && ba), label(a) + " and " + label(b) + " are each stronger than the other");
                    if (p[0] == q[0] && p[1] == q[1]) must(!ab, label(a) + " is stronger than its twin");
                }
            });
            row(c, "Yours: your rule looks at the other monster too", 1, () -> {
                boolean changes = false;
                for (int[] p : probes()) { boolean first = true, seen = false;
                    for (int[] q : probes()) {
                        Object a = make(need("Monster"), "A", p[0], p[1], 0, 0), b = make(need("Monster"), "B", q[0], q[1], 0, 1);
                        boolean ab = bool(a, "isStrongerThan", b);
                        if (first) { seen = ab; first = false; } else if (ab != seen) changes = true;
                    } }
                must(changes, "for each monster, isStrongerThan gave the same answer whatever the other monster was. Use other's values too.");
            });
            row(c, "Yours: more health and more attack is always stronger", 1, () -> {
                for (int[] p : probes()) for (int[] q : probes()) if (p[0] > q[0] && p[1] > q[1]) {
                    Object a = make(need("Monster"), "A", p[0], p[1], 0, 0), b = make(need("Monster"), "B", q[0], q[1], 0, 1);
                    name(a, "a monster with health " + p[0] + " and attack " + p[1]); name(b, "a monster with health " + q[0] + " and attack " + q[1]);
                    must(bool(a, "isStrongerThan", b), label(a) + ".isStrongerThan(" + label(b) + ") is false");
                }
            });
        }
        c.begin("Quest 25 challenge: Side by Side");
        if (!hasMethod(m, "isNextTo")) { c.skip("all checks", 0, "not started"); } else {
            int[][] cases = { { 3, 5, 3, 6, 1 }, { 3, 5, 2, 5, 1 }, { 3, 5, 4, 6, 0 }, { 3, 5, 3, 5, 0 }, { 0, 0, 0, 2, 0 } };
            for (int[] k : cases) row(c, "(" + k[0] + "," + k[1] + ") and (" + k[2] + "," + k[3] + "): " + (k[4] == 1 ? "next to" : "not next to"), 0, () -> {
                Object a = make(need("Monster"), "A", 5, 2, k[0], k[1]), b = make(need("Monster"), "B", 5, 2, k[2], k[3]);
                expect(bool(a, "isNextTo", b), k[4] == 1, label(a) + ".isNextTo(" + label(b) + ")");
            });
        }
    }

    static int[][] probes() { return new int[][] { { 2, 1 }, { 4, 2 }, { 9, 3 }, { 16, 4 }, { 20, 5 }, { 3, 4 }, { 12, 1 } }; }
}
