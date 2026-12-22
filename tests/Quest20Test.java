import java.lang.reflect.Method;

/** Quest 20: Hurt, Alive, Described, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest20Test extends ClassCheck {

    public static void run(Check c) {
        c.begin("Quest 20: Hurt, Alive, Described");
        Class<?> m = find("Monster");
        if (!started("mine/Monster") || !(hasMethod(m, "takeDamage") || hasMethod(m, "isAlive") || hasMethod(m, "describe"))) { c.skip("all checks", 6, "not started"); } else {
            row(c, "takeDamage(3) on 10 health leaves 7, and the maximum stays 10", 1, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                call(o, "takeDamage", 3);
                expect(num(o, "getHealth"), 7, label(o) + ", then takeDamage(3), then getHealth()");
                expect(num(o, "getMaxHealth"), 10, "and getMaxHealth()");
            });
            row(c, "two hits, 4 then 9, on 10 health leave 0, never below", 1, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                call(o, "takeDamage", 4); call(o, "takeDamage", 9);
                expect(num(o, "getHealth"), 0, label(o) + ", then takeDamage(4) and takeDamage(9), then getHealth()");
            });
            row(c, "isAlive: true at 10 and at 1, false at 0", 1, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                expect(bool(o, "isAlive"), true, label(o) + ".isAlive()");
                call(o, "takeDamage", 9);
                expect(bool(o, "isAlive"), true, "after takeDamage(9), isAlive()");
                call(o, "takeDamage", 1);
                expect(bool(o, "isAlive"), false, "after takeDamage(1) more, isAlive()");
            });
            row(c, "a hit on one monster leaves another alone", 1, () -> {
                Object a = make(m, "Ogre", 10, 3, 1, 1), b = make(m, "Grub", 4, 2, 3, 5);
                call(a, "takeDamage", 6);
                expect(num(b, "getHealth"), 4, label(b) + ".getHealth() after the Ogre took 6");
                expect(bool(b, "isAlive"), true, label(b) + ".isAlive() after the Ogre took 6");
            });
            row(c, "Yours: describe() has the name and the health, and changes after a hit", 1, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                String d = str(o, "describe");
                must(d != null && d.contains("Ogre") && d.contains("10"), label(o) + ".describe() gave " + show(d) + ". It needs the name and the health.");
                call(o, "takeDamage", 3);
                String e = str(o, "describe");
                must(e != null && e.contains("7") && !e.equals(d), "after takeDamage(3), describe() gave " + show(e) + ". It needs the health now, 7.");
            });
            row(c, "Yours: describe() is one line of at most 50 characters, different for different monsters", 1, () -> {
                Object[][] made = { { "Grub", 4, 2, 3, 5 }, { "Bat", 4, 2, 3, 5 }, { "Vorg the Pale", 16, 4, 2, 8 } };
                String first = null;
                for (Object[] a : made) {
                    Object x = make(m, a);
                    String d = str(x, "describe");
                    must(d != null && !d.contains("\n") && d.length() <= 50, label(x) + ".describe() gave " + show(d) + ": one line, at most 50 characters.");
                    if (first == null) first = d; else must(!d.equals(first), "two monsters with different names give the same describe(): " + show(d));
                }
            });
        }
        c.begin("Quest 20 challenge: Back from the Brink");
        if (!hasMethod(m, "heal")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "heal(3) at 4 of 10 gives 7 and returns 3", 0, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                call(o, "takeDamage", 6);
                expect(num(o, "heal", 3), 3, "at 4 of 10, heal(3)");
                expect(num(o, "getHealth"), 7, "then getHealth()");
            });
            row(c, "heal(9) at 7 of 10 stops at 10 and returns 3", 0, () -> {
                Object o = make(m, "Ogre", 10, 3, 1, 1);
                call(o, "takeDamage", 3);
                expect(num(o, "heal", 9), 3, "at 7 of 10, heal(9)");
                expect(num(o, "getHealth"), 10, "then getHealth()");
            });
            row(c, "heal on full health returns 0", 0, () -> expect(num(make(m, "Ogre", 10, 3, 1, 1), "heal", 2), 0, "at 10 of 10, heal(2)"));
        }
    }
}
