import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

/** Quest 21: A Hero from a Description, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest21Test extends ClassCheck {
    static final List<String> API = Arrays.asList("getName", "getHealth", "getMaxHealth", "getAttack", "isAlive", "takeDamage", "heal", "setMaxHealth", "isBadlyHurt", "describe", "toString");

    public static void run(Check c) {
        c.begin("Quest 21: A Hero from a Description");
        if (!started("mine/Hero")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "private fields, and new Hero(\"Rook\", 10, 4) gives back what it was given", 1, () -> {
                Class<?> h = need("Hero");
                must(!fields(h, false).isEmpty(), "Hero has no instance variables yet");
                for (Field f : fields(h, false)) must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
                Object r = make(h, "Rook", 10, 4);
                expect(str(r, "getName"), "Rook", label(r) + ".getName()");
                expect(num(r, "getHealth"), 10, label(r) + ".getHealth()");
                expect(num(r, "getMaxHealth"), 10, label(r) + ".getMaxHealth()");
                expect(num(r, "getAttack"), 4, label(r) + ".getAttack()");
            });
            row(c, "takeDamage: 3 on 10 leaves 7, and 15 more leaves 0", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4);
                call(r, "takeDamage", 3); expect(num(r, "getHealth"), 7, label(r) + ", takeDamage(3), getHealth()");
                call(r, "takeDamage", 15); expect(num(r, "getHealth"), 0, "then takeDamage(15), getHealth()");
            });
            row(c, "heal: 3 at 4 of 10 returns 3, then 9 stops at 10 and returns 3", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4);
                call(r, "takeDamage", 6);
                expect(num(r, "heal", 3), 3, "at 4 of 10, heal(3)");
                expect(num(r, "getHealth"), 7, "then getHealth()");
                expect(num(r, "heal", 9), 3, "then heal(9)");
                expect(num(r, "getHealth"), 10, "then getHealth()");
            });
            row(c, "isAlive: true above 0, false at 0", 1, () -> {
                Object r = make(need("Hero"), "Mote", 7, 3);
                expect(bool(r, "isAlive"), true, label(r) + ".isAlive()");
                call(r, "takeDamage", 6); expect(bool(r, "isAlive"), true, "after takeDamage(6), isAlive()");
                call(r, "takeDamage", 1); expect(bool(r, "isAlive"), false, "after takeDamage(1) more, isAlive()");
            });
            row(c, "setMaxHealth: 6 at 10 of 10 gives 6 of 6, then 12 gives 6 of 12", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4);
                call(r, "setMaxHealth", 6);
                expect(num(r, "getHealth"), 6, label(r) + ", setMaxHealth(6), getHealth()");
                expect(num(r, "getMaxHealth"), 6, "and getMaxHealth()");
                call(r, "setMaxHealth", 12);
                expect(num(r, "getHealth"), 6, "then setMaxHealth(12), getHealth()");
                expect(num(r, "getMaxHealth"), 12, "and getMaxHealth()");
            });
            row(c, "Yours: a public method of your own with no parameters that returns a String", 1, () -> yours(need("Hero")));
            row(c, "Yours: its line has the hero's name and is at most 60 characters", 1, () -> {
                Method y = yours(need("Hero"));
                for (Object[] a : new Object[][] { { "Rook", 10, 4 }, { "Mote", 7, 3 }, { "Isolde", 9, 2 } }) {
                    Object x = make(need("Hero"), a);
                    String v = str(x, y.getName());
                    must(v != null && v.contains((String) a[0]), label(x) + "." + y.getName() + "() gave " + show(v) + ". It needs the hero's name.");
                    must(v.length() <= 60 && !v.contains("\n"), label(x) + "." + y.getName() + "() is " + v.length() + " characters. At most 60, on one line.");
                }
            });
        }
        c.begin("Quest 21 challenge: Badly Hurt");
        Class<?> h = find("Hero");
        if (!hasMethod(h, "isBadlyHurt")) { c.skip("all checks", 0, "not started"); } else {
            int[][] cases = { { 10, 3, 1 }, { 10, 4, 0 }, { 7, 2, 1 }, { 7, 3, 0 }, { 9, 2, 1 }, { 9, 3, 0 } };
            for (int[] k : cases) {
                row(c, "max " + k[0] + ", health " + k[1] + ": " + (k[2] == 1 ? "badly hurt" : "not badly hurt"), 0, () -> {
                    Object r = make(h, "Rook", k[0], 4);
                    call(r, "takeDamage", k[0] - k[1]);
                    expect(bool(r, "isBadlyHurt"), k[2] == 1, label(r) + ", takeDamage(" + (k[0] - k[1]) + "), isBadlyHurt()");
                });
            }
        }
    }

    static Method yours(Class<?> h) throws Fail {
        for (Method x : h.getDeclaredMethods())
            if (Modifier.isPublic(x.getModifiers()) && !Modifier.isStatic(x.getModifiers()) && x.getParameterCount() == 0 && x.getReturnType() == String.class && !API.contains(x.getName())) return x;
        throw new Fail("there is no public method of your own in Hero with no parameters that returns a String");
    }
}
