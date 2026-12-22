/** Quest 34: Find It, and its challenge. Written by hand (teacher/spring/tests). No Yours on this one. */
public class Quest34Test extends ClassCheck {
    static final String[] SORTED = { "Ashmoth", "Bat", "Cinderling", "Dreg", "Ember", "Fang", "Ghoul", "Glumtoad", "Grub", "Imp", "Mirewisp", "Mole", "Ogre", "Rattlebones", "Wisp", "Wraith" };

    public static void run(Check c) {
        c.begin("Quest 34: Find It");
        Class<?> k = find("Bestiary");
        if (!started("mine/Bestiary") || !(hasMethod(k, "linearSearch") || hasMethod(k, "binarySearch"))) { c.skip("all checks", 5, "not started"); } else {
            row(c, "linearSearch(name): the index, or -1", 1, () -> {
                Object b = make(need("Bestiary"), 4);
                call(b, "set", 0, "Wisp", 6, 3); call(b, "set", 1, "Toad", 9, 1); call(b, "set", 2, "Wisp", 2, 1);
                name(b, "a bestiary of Wisp, Toad, Wisp and an empty slot");
                expect(num(b, "linearSearch", "Wisp"), 0, label(b) + ".linearSearch(\"Wisp\")");
                expect(num(b, "linearSearch", new String("Toad")), 1, label(b) + ".linearSearch(a new String \"Toad\")");
                expect(num(b, "linearSearch", "Imp"), -1, label(b) + ".linearSearch(\"Imp\"), past the empty slot");
            });
            row(c, "binarySearch finds every name in a sorted array of 16", 1, () -> {
                for (int i = 0; i < SORTED.length; i++) expect(numS(need("Bestiary"), "binarySearch", SORTED, SORTED[i]), i, "Bestiary.binarySearch(sorted, \"" + SORTED[i] + "\")");
            });
            row(c, "binarySearch returns -1 for names that are not there", 1, () -> {
                for (String t : new String[] { "Aardvark", "Goblin", "Zombie", "Mog" }) expect(numS(need("Bestiary"), "binarySearch", SORTED, t), -1, "Bestiary.binarySearch(sorted, \"" + t + "\")");
            });
            row(c, "it never needs more than 5 probes for 16 names", 1, () -> {
                for (String t : new String[] { "Ashmoth", "Wraith", "Glumtoad", "Mog" }) {
                    callS("resetProbes");
                    numS(need("Bestiary"), "binarySearch", SORTED, t);
                    int p = numS(need("Bestiary"), "getProbes");
                    must(p >= 1 && p <= 5, "searching for " + t + " took " + p + " probes. Halving 16 names needs at most 5.");
                }
            });
            row(c, "one array of one name, and an empty array", 1, () -> {
                expect(numS(need("Bestiary"), "binarySearch", new String[] { "Imp" }, "Imp"), 0, "Bestiary.binarySearch({\"Imp\"}, \"Imp\")");
                expect(numS(need("Bestiary"), "binarySearch", new String[0], "Imp"), -1, "Bestiary.binarySearch({}, \"Imp\")");
            });
        }
        c.begin("Quest 34 challenge: Where It Would Go");
        if (!hasMethod(k, "insertAt")) { c.skip("all checks", 0, "not started"); } else {
            String[] t = { "Aardvark", "Bear", "Goblin", "Zombie", "Grub" };
            int[] want = { 0, 2, 8, 16, 8 };
            for (int i = 0; i < t.length; i++) { int x = i; row(c, "insertAt(sorted, \"" + t[x] + "\") is " + want[x], 0, () -> expect(numS(need("Bestiary"), "insertAt", SORTED, t[x]), want[x], "Bestiary.insertAt(sorted, \"" + t[x] + "\")")); }
        }
    }

    static void callS(String m) throws Fail { objS(need("Bestiary"), m); }
}
