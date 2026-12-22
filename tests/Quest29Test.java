/** Quest 29: Who Leads the Pack, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest29Test extends ClassCheck {

    /** A bestiary from names, health and attack. */
    static Object pack(String[] n, int[] hp, int[] atk) throws Fail {
        Object b = make(need("Bestiary"), n.length);
        for (int i = 0; i < n.length; i++) call(b, "set", i, n[i], hp[i], atk[i]);
        String s = "";
        for (int i = 0; i < n.length; i++) s += (i > 0 ? ", " : "") + n[i] + " " + hp[i] + "/" + atk[i];
        name(b, "a bestiary of " + s);
        return b;
    }
    static Object a() throws Fail { return pack(new String[] { "Wisp", "Toad", "Bat", "Ogre" }, new int[] { 6, 9, 3, 9 }, new int[] { 3, 1, 3, 4 }); }
    static Object b() throws Fail { return pack(new String[] { "Imp", "Grub", "Mole" }, new int[] { 2, 7, 2 }, new int[] { 4, 1, 2 }); }

    public static void run(Check c) {
        c.begin("Quest 29: Who Leads the Pack");
        Class<?> k = find("Bestiary");
        if (!started("mine/Bestiary") || !(hasMethod(k, "strongestIndex") || hasMethod(k, "weakestIndex") || hasMethod(k, "countAbove") || hasMethod(k, "contains"))) { c.skip("all checks", 6, "not started"); } else {
            row(c, "strongestIndex: the most health, a tie to the first", 1, () -> {
                Object x = a(); expect(num(x, "strongestIndex"), 1, label(x) + ".strongestIndex()");
                Object y = b(); expect(num(y, "strongestIndex"), 1, label(y) + ".strongestIndex()");
            });
            row(c, "weakestIndex: the least health, a tie to the first", 1, () -> {
                Object x = a(); expect(num(x, "weakestIndex"), 2, label(x) + ".weakestIndex()");
                Object y = b(); expect(num(y, "weakestIndex"), 0, label(y) + ".weakestIndex()");
            });
            row(c, "countAbove(hp) counts health strictly above hp", 1, () -> {
                Object x = a();
                expect(num(x, "countAbove", 6), 2, label(x) + ".countAbove(6)");
                expect(num(x, "countAbove", 0), 4, label(x) + ".countAbove(0)");
                expect(num(x, "countAbove", 9), 0, label(x) + ".countAbove(9)");
            });
            row(c, "contains(name), with equals", 1, () -> {
                Object x = a();
                expect(bool(x, "contains", "Bat"), true, label(x) + ".contains(\"Bat\")");
                expect(bool(x, "contains", new String("Ogre")), true, label(x) + ".contains(a new String \"Ogre\")");
                expect(bool(x, "contains", "Imp"), false, label(x) + ".contains(\"Imp\")");
            });
            row(c, "Yours: bossIndex() is always one of the monsters", 1, () -> {
                for (Object x : new Object[] { a(), b() }) { int i = num(x, "bossIndex"); must(i >= 0 && i < num(x, "size"), label(x) + ".bossIndex() gave " + i); }
                Object one = pack(new String[] { "Lone" }, new int[] { 5 }, new int[] { 2 });
                expect(num(one, "bossIndex"), 0, label(one) + ".bossIndex()");
            });
            row(c, "Yours: the pick depends on the monsters' values, not only their places", 1, () -> {
                Object x = pack(new String[] { "A", "B", "C" }, new int[] { 2, 12, 3 }, new int[] { 1, 4, 1 });
                Object y = pack(new String[] { "A", "B", "C" }, new int[] { 12, 2, 3 }, new int[] { 4, 1, 1 });
                must(num(x, "bossIndex") != num(y, "bossIndex"), "bossIndex() picked the same place for " + label(x) + " and for " + label(y));
            });
        }
        c.begin("Quest 29 challenge: The Whole Pack");
        if (!hasMethod(k, "totalHealth")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "totalHealth() adds every monster's health", 0, () -> { Object x = a(); expect(num(x, "totalHealth"), 27, label(x) + ".totalHealth()"); Object y = b(); expect(num(y, "totalHealth"), 11, label(y) + ".totalHealth()"); });
        }
    }
}
