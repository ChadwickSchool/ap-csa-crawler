import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

/** Quest 18: Your Monster, and its challenge. Written by hand (teacher/spring/tests): a class has no main to run. */
public class Quest18Test extends ClassCheck {
    static final List<String> API = Arrays.asList("getName", "getHealth", "getMaxHealth", "getAttack", "getRow", "getCol");

    public static void run(Check c) {
        c.begin("Quest 18: Your Monster");
        if (!started("mine/Monster")) { c.skip("all checks", 7, "not started"); } else {
            Class<?> m = find("Monster");
            row(c, "every instance variable is private", 1, () -> {
                Class<?> k = need("Monster");
                List<Field> fs = fields(k, false);
                must(!fs.isEmpty(), "Monster has no instance variables yet");
                for (Field f : fs) must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
            });
            row(c, "new Monster(\"Grub\", 4, 2, 3, 5): the name and the attack", 1, () -> {
                Object g = make(need("Monster"), "Grub", 4, 2, 3, 5);
                expect(str(g, "getName"), "Grub", label(g) + ".getName()");
                expect(num(g, "getAttack"), 2, label(g) + ".getAttack()");
            });
            row(c, "health and the maximum both start at the health given", 1, () -> {
                Object g = make(need("Monster"), "Grub", 4, 2, 3, 5);
                expect(num(g, "getHealth"), 4, label(g) + ".getHealth()");
                expect(num(g, "getMaxHealth"), 4, label(g) + ".getMaxHealth()");
                Object o = make(need("Monster"), "Ogre", 9, 3, 1, 1);
                expect(num(o, "getHealth"), 9, label(o) + ".getHealth()");
                expect(num(o, "getMaxHealth"), 9, label(o) + ".getMaxHealth()");
            });
            row(c, "the row comes first, then the column", 1, () -> {
                Object g = make(need("Monster"), "Grub", 4, 2, 3, 5);
                expect(num(g, "getRow"), 3, label(g) + ".getRow()");
                expect(num(g, "getCol"), 5, label(g) + ".getCol()");
            });
            row(c, "two monsters keep their own values", 1, () -> {
                Object g = make(need("Monster"), "Grub", 4, 2, 3, 5);
                Object o = make(need("Monster"), "Ogre", 9, 3, 1, 1);
                String after = " after " + label(o) + " was made";
                expect(str(g, "getName"), "Grub", label(g) + ".getName()" + after);
                expect(num(g, "getHealth"), 4, label(g) + ".getHealth()" + after);
                expect(num(g, "getAttack"), 2, label(g) + ".getAttack()" + after);
                expect(num(g, "getRow"), 3, label(g) + ".getRow()" + after);
                expect(num(o, "getCol"), 1, label(o) + ".getCol()");
            });
            row(c, "Yours: a private String of your own, with a getter", 1, () -> yourGetter(need("Monster")));
            row(c, "Yours: its getter gives 1 to 60 characters for every monster", 1, () -> {
                Method g = yourGetter(need("Monster"));
                Object[][] made = { { "Grub", 4, 2, 3, 5 }, { "Bat", 3, 3, 1, 2 }, { "Ogre", 9, 3, 1, 1 }, { "Vorg the Pale", 16, 4, 2, 8 } };
                for (Object[] a : made) {
                    Object x = make(need("Monster"), a);
                    String v = str(x, g.getName());
                    must(v != null && !v.isEmpty(), label(x) + "." + g.getName() + "() gave " + show(v) + ". Give every monster a value in the constructor.");
                    must(v.length() <= 60 && !v.contains("\n"), label(x) + "." + g.getName() + "() gave " + v.length() + " characters. At most 60, on one line.");
                }
            });
        }
        c.begin("Quest 18 challenge: The Chest");
        if (!started("mine/Chest")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "new Chest(40, true): the gold, and locked", 0, () -> {
                Object x = make(need("Chest"), 40, true);
                expect(num(x, "getGold"), 40, label(x) + ".getGold()");
                expect(bool(x, "isLocked"), true, label(x) + ".isLocked()");
            });
            row(c, "two chests keep their own values", 0, () -> {
                Object a = make(need("Chest"), 40, true);
                Object b = make(need("Chest"), 0, false);
                expect(num(a, "getGold"), 40, label(a) + ".getGold() after " + label(b) + " was made");
                expect(bool(a, "isLocked"), true, label(a) + ".isLocked() after " + label(b) + " was made");
                expect(bool(b, "isLocked"), false, label(b) + ".isLocked()");
            });
            row(c, "every instance variable is private", 0, () -> {
                for (Field f : fields(need("Chest"), false)) must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
            });
        }
    }

    /** The student's own getter: public, no parameters, returns a String, not one of the six, and hands back a private String that is not the name. */
    static Method yourGetter(Class<?> k) throws Fail {
        Method found = null;
        for (Method x : k.getDeclaredMethods())
            if (Modifier.isPublic(x.getModifiers()) && !Modifier.isStatic(x.getModifiers()) && x.getParameterCount() == 0 && x.getReturnType() == String.class
                    && !API.contains(x.getName()) && !x.getName().equals("describe") && !x.getName().equals("toString")) { found = x; break; }
        must(found != null, "there is no public method of your own with no parameters that returns a String");
        int strings = 0;
        for (Field f : fields(k, false)) if (f.getType() == String.class && Modifier.isPrivate(f.getModifiers())) strings++;
        must(strings >= 2, "Monster needs a private String field of your own, besides the name");
        Object g = make(k, "Grub", 4, 2, 3, 5);
        String v = str(g, found.getName());
        boolean fromField = false;
        for (Field f : fields(k, false)) if (f.getType() == String.class && v != null && v.equals(peek(g, f)) && !"Grub".equals(peek(g, f))) fromField = true;
        must(fromField, found.getName() + "() should return your own private String field, and that field is not the name");
        return found;
    }
}
