import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/** Quest 31: Your Inventory, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest31Test extends ClassCheck {
    static final java.util.List<String> TAKEN = java.util.List.of("potion", "gold", "shield", "arrow", "stone", "key");

    public static void run(Check c) {
        c.begin("Quest 31: Your Inventory");
        if (!started("mine/Inventory")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "one private ArrayList<String>", 1, () -> {
                boolean list = false;
                for (Field f : fields(need("Inventory"), false)) {
                    must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
                    if (f.getType() == java.util.ArrayList.class) list = true;
                }
                must(list, "Inventory needs a private ArrayList<String> for the items");
            });
            row(c, "add, then count and size", 1, () -> {
                Object v = make(need("Inventory"));
                call(v, "add", "potion"); call(v, "add", "arrow"); call(v, "add", "potion");
                expect(num(v, "count", "potion"), 2, "count(\"potion\") after adding potion, arrow, potion");
                expect(num(v, "count", "stone"), 0, "count(\"stone\")");
                expect(num(v, "size"), 3, "size()");
            });
            row(c, "addMany(item, count)", 1, () -> {
                Object v = make(need("Inventory"));
                call(v, "addMany", "arrow", 3); call(v, "addMany", "stone", 0);
                expect(num(v, "count", "arrow"), 3, "count(\"arrow\") after addMany(\"arrow\", 3)");
                expect(num(v, "size"), 3, "size() after addMany(\"stone\", 0) too");
            });
            row(c, "remove(item) takes one copy and returns true", 1, () -> {
                Object v = make(need("Inventory"));
                call(v, "addMany", "potion", 2); call(v, "add", "arrow");
                expect(bool(v, "remove", "potion"), true, "remove(\"potion\") with two potions");
                expect(num(v, "count", "potion"), 1, "then count(\"potion\")");
                expect(num(v, "size"), 2, "then size()");
            });
            row(c, "remove(item) with none returns false and changes nothing", 1, () -> {
                Object v = make(need("Inventory"));
                call(v, "add", "arrow");
                expect(bool(v, "remove", "shield"), false, "remove(\"shield\") with no shield");
                expect(num(v, "size"), 1, "then size()");
            });
            row(c, "Yours: yourItem() is one new lowercase word", 1, () -> {
                String w = strS(need("Inventory"), "yourItem");
                must(w != null && w.matches("[a-z]{3,12}"), "Inventory.yourItem() gave " + show(w) + ". One lowercase word, 3 to 12 letters.");
                must(!TAKEN.contains(w), w + " is already an item in the game");
            });
            row(c, "Yours: yourItemHeals() is from 1 to 4", 1, () -> {
                int h = numS(need("Inventory"), "yourItemHeals");
                must(h >= 1 && h <= 4, "Inventory.yourItemHeals() gave " + h + ". From 1 to 4.");
            });
        }
        c.begin("Quest 31 challenge: How Many Kinds");
        if (!hasMethod(find("Inventory"), "kinds")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "kinds() counts different items once each", 0, () -> {
                Object v = make(need("Inventory"));
                expect(num(v, "kinds"), 0, "kinds() when empty");
                call(v, "addMany", "arrow", 3); call(v, "add", "potion"); call(v, "add", "arrow");
                expect(num(v, "kinds"), 2, "kinds() with arrows and a potion");
            });
        }
    }
}
