/** Quest 32: Your Party, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest32Test extends ClassCheck {

    /** A party of heroes: name, health, attack, and how much damage each has taken. */
    static Object party(Object[][] heroes) throws Fail {
        Object p = make(need("Party"));
        String s = "";
        for (Object[] h : heroes) {
            Object x = make(need("Hero"), h[0], h[1], h[2]);
            if (h.length > 3) call(x, "takeDamage", h[3]);
            call(p, "add", x);
            s += (s.isEmpty() ? "" : ", ") + h[0] + " " + num(x, "getHealth") + "/" + h[1] + " attack " + h[2];
        }
        name(p, "a party of " + s);
        return p;
    }
    static Object three() throws Fail { return party(new Object[][] { { "Rook", 10, 4 }, { "Mote", 7, 3, 2 }, { "Ivy", 8, 5 } }); }

    public static void run(Check c) {
        c.begin("Quest 32: Your Party");
        Class<?> k = find("Party");
        if (!started("mine/Party")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "add, size and get(index) return the same heroes, in order", 1, () -> {
                Object p = three();
                expect(num(p, "size"), 3, label(p) + ".size()");
                expect(str(call(p, "get", 2), "getName"), "Ivy", label(p) + ".get(2).getName()");
            });
            row(c, "totalHealth adds health now, not the maximum", 1, () -> { Object p = three(); expect(num(p, "totalHealth"), 23, label(p) + ".totalHealth()"); });
            row(c, "strongestIndex: the biggest attack, a tie to the first", 1, () -> {
                Object p = three(); expect(num(p, "strongestIndex"), 2, label(p) + ".strongestIndex()");
                Object q = party(new Object[][] { { "Rook", 10, 4 }, { "Mote", 7, 4 } }); expect(num(q, "strongestIndex"), 0, label(q) + ".strongestIndex()");
            });
            row(c, "anyAlive: false only when every hero is at 0", 1, () -> {
                Object p = party(new Object[][] { { "Rook", 10, 4, 10 }, { "Mote", 7, 3, 6 } }); expect(bool(p, "anyAlive"), true, label(p) + ".anyAlive()");
                Object q = party(new Object[][] { { "Rook", 10, 4, 10 }, { "Mote", 7, 3, 7 } }); expect(bool(q, "anyAlive"), false, label(q) + ".anyAlive()");
            });
            row(c, "find(name): its index, or -1", 1, () -> {
                Object p = three();
                expect(num(p, "find", "Mote"), 1, label(p) + ".find(\"Mote\")");
                expect(num(p, "find", new String("Ivy")), 2, label(p) + ".find(a new String \"Ivy\")");
                expect(num(p, "find", "Ash"), -1, label(p) + ".find(\"Ash\")");
            });
            row(c, "Yours: nextLeader(fallen) is a living hero, never the fallen one, or -1", 1, () -> {
                Object[][][] ps = { { { "Rook", 10, 4, 10 }, { "Mote", 7, 3 }, { "Ivy", 8, 5, 3 } }, { { "Rook", 10, 4 }, { "Mote", 7, 3, 7 }, { "Ivy", 8, 5 } }, { { "Rook", 10, 4, 10 }, { "Mote", 7, 3, 7 } } };
                for (Object[][] h : ps) for (int f = 0; f < h.length; f++) {
                    Object p = party(h);
                    int i = num(p, "nextLeader", f);
                    boolean someone = false;
                    for (int j = 0; j < h.length; j++) if (j != f && bool(call(p, "get", j), "isAlive")) someone = true;
                    if (!someone) expect(i, -1, label(p) + ".nextLeader(" + f + "), with nobody else standing");
                    else must(i >= 0 && i < h.length && i != f && bool(call(p, "get", i), "isAlive"), label(p) + ".nextLeader(" + f + ") gave " + i + ", which is not another living hero");
                }
            });
            row(c, "Yours: your rule picks differently in two different parties", 1, () -> {
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                Object[][][] ps = { { { "Rook", 10, 4 }, { "Mote", 7, 3 }, { "Ivy", 9, 5 } }, { { "Rook", 10, 4 }, { "Mote", 9, 3 }, { "Ivy", 7, 5 } }, { { "Rook", 10, 4 }, { "Mote", 9, 5 }, { "Ivy", 7, 3 } }, { { "Rook", 10, 4 }, { "Mote", 7, 3, 6 }, { "Ivy", 9, 5 } } };
                for (Object[][] h : ps) seen.add(num(party(h), "nextLeader", 0));
                must(seen.size() >= 2, "nextLeader(0) gave " + seen + " for four different parties. Your rule should look at the heroes.");
            });
        }
        c.begin("Quest 32 challenge: Roll Call");
        if (!hasMethod(k, "names")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "names() lists every name, separated by a comma and a space", 0, () -> { Object p = three(); expect(str(p, "names"), "Rook, Mote, Ivy", label(p) + ".names()"); });
            row(c, "an empty party gives \"\"", 0, () -> expect(str(make(need("Party")), "names"), "", "new Party().names()"));
        }
    }
}
