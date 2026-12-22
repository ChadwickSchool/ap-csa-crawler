import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Quest 23: Static Combat, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest23Test extends ClassCheck {

    public static void run(Check c) {
        c.begin("Quest 23: Static Combat");
        Class<?> k = find("Combat"), m = find("Monster");
        if (!started("mine/Combat") || !(hasMethod(k, "damage") || hasMethod(k, "clamp") || hasMethod(k, "distance") || hasMethod(m, "getMade"))) { c.skip("all checks", 7, "not started"); } else {
            row(c, "damage: 4 against 1 is 3, 1 against 4 is 1, 3 against 3 is 1", 1, () -> {
                expect(numS(need("Combat"), "damage", 4, 1), 3, "Combat.damage(4, 1)");
                expect(numS(need("Combat"), "damage", 1, 4), 1, "Combat.damage(1, 4)");
                expect(numS(need("Combat"), "damage", 3, 3), 1, "Combat.damage(3, 3)");
            });
            row(c, "clamp keeps a value from low to high, both ends included", 1, () -> {
                int[][] cases = { { 5, 0, 3, 3 }, { -2, 0, 3, 0 }, { 2, 0, 3, 2 }, { 0, 0, 3, 0 }, { 3, 0, 3, 3 }, { 7, 2, 9, 7 } };
                for (int[] a : cases) expect(numS(need("Combat"), "clamp", a[0], a[1], a[2]), a[3], "Combat.clamp(" + a[0] + ", " + a[1] + ", " + a[2] + ")");
            });
            row(c, "distance counts across and down, never negative", 1, () -> {
                expect(numS(need("Combat"), "distance", 1, 1, 4, 5), 7, "Combat.distance(1, 1, 4, 5)");
                expect(numS(need("Combat"), "distance", 4, 5, 1, 1), 7, "Combat.distance(4, 5, 1, 1)");
                expect(numS(need("Combat"), "distance", 2, 6, 2, 6), 0, "Combat.distance(2, 6, 2, 6)");
                expect(numS(need("Combat"), "distance", 0, 3, 2, 1), 4, "Combat.distance(0, 3, 2, 1)");
            });
            row(c, "Monster.getMade() goes up by 1 for every new Monster, from either constructor", 1, () -> {
                int start = numS(need("Monster"), "getMade");
                make(need("Monster"), "Grub", 4, 2, 3, 5);
                expect(numS(need("Monster"), "getMade"), start + 1, "Monster.getMade() after one new Monster(\"Grub\", 4, 2, 3, 5)");
                make(need("Monster"), "Bat", 3);
                expect(numS(need("Monster"), "getMade"), start + 2, "Monster.getMade() after a new Monster(\"Bat\", 3) too");
            });
            row(c, "the count is a private static field", 1, () -> {
                boolean ok = false;
                for (Field f : fields(need("Monster"), true)) if (f.getType() == int.class && Modifier.isPrivate(f.getModifiers())) ok = true;
                must(ok, "Monster needs a private static int that counts the monsters made");
            });
            row(c, "Yours: Combat.eachTurn gives \"\" on some turns from 1 to 12 and a line on others", 1, () -> {
                boolean empty = false, line = false;
                for (int t = 1; t <= 12; t++) { String s = strS(need("Combat"), "eachTurn", t); if (s == null || s.isEmpty()) empty = true; else line = true; }
                must(empty, "Combat.eachTurn gave a line on every turn from 1 to 12. Some turns should give \"\".");
                must(line, "Combat.eachTurn gave \"\" on every turn from 1 to 12.");
            });
            row(c, "Yours: the same turn gives the same line, at most 60 characters", 1, () -> {
                for (int t = 1; t <= 40; t++) {
                    String a = strS(need("Combat"), "eachTurn", t), b = strS(need("Combat"), "eachTurn", t);
                    must(a != null && a.equals(b), "Combat.eachTurn(" + t + ") gave " + show(a) + " and then " + show(b));
                    must(a.length() <= 60 && !a.contains("\n"), "Combat.eachTurn(" + t + ") is " + a.length() + " characters. At most 60, on one line.");
                }
            });
        }
        c.begin("Quest 23 challenge: Percent");
        if (!hasMethod(k, "percent")) { c.skip("all checks", 0, "not started"); } else {
            int[][] cases = { { 3, 4, 75 }, { 1, 3, 33 }, { 7, 7, 100 }, { 5, 0, 0 }, { 0, 9, 0 } };
            for (int[] a : cases) row(c, "percent(" + a[0] + ", " + a[1] + ") is " + a[2], 0, () -> expect(numS(need("Combat"), "percent", a[0], a[1]), a[2], "Combat.percent(" + a[0] + ", " + a[1] + ")"));
        }
    }
}
