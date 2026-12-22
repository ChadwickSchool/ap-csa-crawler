import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/** Quest 27: Your Bestiary, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest27Test extends ClassCheck {

    public static void run(Check c) {
        c.begin("Quest 27: Your Bestiary");
        if (!started("mine/Bestiary")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "three private arrays: a String[] and two int[]", 1, () -> {
                int strings = 0, ints = 0;
                for (Field f : fields(need("Bestiary"), false)) {
                    must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
                    if (f.getType() == String[].class) strings++;
                    if (f.getType() == int[].class) ints++;
                }
                must(strings >= 1 && ints >= 2, "Bestiary needs a private String[] for the names and private int[]s for the health and the attack");
            });
            row(c, "new Bestiary(5).size() is 5", 1, () -> {
                expect(num(make(need("Bestiary"), 5), "size"), 5, "new Bestiary(5).size()");
                expect(num(make(need("Bestiary"), 2), "size"), 2, "new Bestiary(2).size()");
            });
            row(c, "set(2, \"Wisp\", 6, 3), then the getters at index 2", 1, () -> {
                Object b = make(need("Bestiary"), 5);
                call(b, "set", 2, "Wisp", 6, 3);
                String w = " after set(2, \"Wisp\", 6, 3)";
                expect(str(b, "getName", 2), "Wisp", "getName(2)" + w);
                expect(num(b, "getHealth", 2), 6, "getHealth(2)" + w);
                expect(num(b, "getAttack", 2), 3, "getAttack(2)" + w);
            });
            row(c, "a slot nobody set holds null and 0", 1, () -> {
                Object b = make(need("Bestiary"), 5);
                call(b, "set", 2, "Wisp", 6, 3);
                expect(str(b, "getName", 0), null, "getName(0) on a new Bestiary(5)");
                expect(num(b, "getHealth", 4), 0, "getHealth(4) on a new Bestiary(5)");
            });
            row(c, "two bestiaries keep their own arrays", 1, () -> {
                Object a = make(need("Bestiary"), 3), b = make(need("Bestiary"), 3);
                call(a, "set", 0, "Wisp", 6, 3);
                call(b, "set", 0, "Toad", 9, 1);
                expect(str(a, "getName", 0), "Wisp", "the first bestiary's getName(0) after the second set its own");
                expect(num(a, "getHealth", 0), 6, "and its getHealth(0)");
            });
            row(c, "Yours: Bestiary.yours() has 4 to 6 monsters, every slot filled, no name twice", 1, () -> {
                Object y = objS(need("Bestiary"), "yours");
                must(y != null, "Bestiary.yours() returned null");
                int n = num(y, "size");
                must(n >= 4 && n <= 6, "Bestiary.yours() has " + n + " slots. Make it 4 to 6.");
                java.util.List<String> seen = new java.util.ArrayList<>();
                for (int i = 0; i < n; i++) {
                    String name = str(y, "getName", i);
                    must(name != null && !name.isEmpty() && !name.contains(" "), "slot " + i + " has the name " + show(name) + ". One word, in every slot.");
                    must(!seen.contains(name), "the name " + name + " is there twice");
                    seen.add(name);
                }
            });
            row(c, "Yours: every one has health 2 to 12 and attack 1 to 4", 1, () -> {
                Object y = objS(need("Bestiary"), "yours");
                for (int i = 0; i < num(y, "size"); i++) {
                    int hp = num(y, "getHealth", i), atk = num(y, "getAttack", i);
                    must(hp >= 2 && hp <= 12, str(y, "getName", i) + " has health " + hp + ". From 2 to 12.");
                    must(atk >= 1 && atk <= 4, str(y, "getName", i) + " has attack " + atk + ". From 1 to 4.");
                }
            });
        }
        c.begin("Quest 27 challenge: Every Slot Filled");
        if (!hasMethod(find("Bestiary"), "isFull")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "a new Bestiary(3) is not full", 0, () -> expect(bool(make(need("Bestiary"), 3), "isFull"), false, "new Bestiary(3).isFull()"));
            row(c, "two of three set: not full. All three: full", 0, () -> {
                Object b = make(need("Bestiary"), 3);
                call(b, "set", 0, "Wisp", 6, 3); call(b, "set", 2, "Toad", 9, 1);
                expect(bool(b, "isFull"), false, "isFull() with slots 0 and 2 set");
                call(b, "set", 1, "Bat", 3, 3);
                expect(bool(b, "isFull"), true, "isFull() with all three set");
            });
        }
    }
}
