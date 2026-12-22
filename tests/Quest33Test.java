/** Quest 33: Wearing Off, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest33Test extends ClassCheck {
    static final java.util.List<String> TAKEN = java.util.List.of("might", "guard", "regen");

    static String state(Object p) throws Fail { String s = ""; for (int i = 0; i < num(p, "size"); i++) s += (i > 0 ? ", " : "") + str(p, "getName", i) + " " + num(p, "getTurns", i); return s; }

    public static void run(Check c) {
        c.begin("Quest 33: Wearing Off");
        Class<?> k = find("Powerups");
        if (!started("mine/Powerups")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "add, then size, getName and getTurns", 1, () -> {
                Object p = make(need("Powerups"));
                call(p, "add", "might", 3); call(p, "add", "guard", 5);
                expect(state(p), "might 3, guard 5", "after add(\"might\", 3) and add(\"guard\", 5), the names and turns");
            });
            row(c, "adding one you have tops up its turns, no second copy", 1, () -> {
                Object p = make(need("Powerups"));
                call(p, "add", "might", 3); call(p, "add", "guard", 5); call(p, "add", "might", 6);
                expect(state(p), "might 6, guard 5", "after add(\"might\", 6) as well");
            });
            row(c, "bonus(name, amount): the amount when it is on, 0 when not", 1, () -> {
                Object p = make(need("Powerups"));
                call(p, "add", "guard", 5);
                expect(num(p, "bonus", "guard", 2), 2, "bonus(\"guard\", 2) with guard on");
                expect(num(p, "bonus", "might", 2), 0, "bonus(\"might\", 2) with might off");
            });
            row(c, "tick() takes a turn off each and returns what wore off", 1, () -> {
                Object p = make(need("Powerups"));
                call(p, "add", "might", 1); call(p, "add", "guard", 3);
                expect(str(p, "tick"), "might", "tick() with might at 1 and guard at 3");
                expect(state(p), "guard 2", "then the names and turns");
                expect(str(p, "tick"), "", "a second tick()");
            });
            row(c, "two side by side wearing off are both removed", 1, () -> {
                Object p = make(need("Powerups"));
                call(p, "add", "regen", 2); call(p, "add", "might", 1); call(p, "add", "guard", 1); call(p, "add", "haste", 4);
                String gone = str(p, "tick");
                must(gone != null && gone.contains("might") && gone.contains("guard") && !gone.contains("regen"), "tick() returned " + show(gone) + ". might and guard both wore off.");
                expect(state(p), "regen 1, haste 3", "then the names and turns");
            });
            row(c, "Yours: yourPowerup() is one new lowercase word", 1, () -> {
                String w = strS(need("Powerups"), "yourPowerup");
                must(w != null && w.matches("[a-z]{3,12}"), "Powerups.yourPowerup() gave " + show(w) + ". One lowercase word, 3 to 12 letters.");
                must(!TAKEN.contains(w), w + " is already a powerup in the game");
            });
            row(c, "Yours: yourTurns() is from 3 to 15", 1, () -> { int t = numS(need("Powerups"), "yourTurns"); must(t >= 3 && t <= 15, "Powerups.yourTurns() gave " + t + ". From 3 to 15."); });
        }
        c.begin("Quest 33 challenge: Longest Left");
        if (!hasMethod(k, "longest")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "longest() names the one with the most turns left, \"\" when none", 0, () -> {
                Object p = make(need("Powerups"));
                expect(str(p, "longest"), "", "longest() with nothing on");
                call(p, "add", "might", 3); call(p, "add", "guard", 7); call(p, "add", "regen", 7);
                expect(str(p, "longest"), "guard", "longest() with might 3, guard 7, regen 7");
            });
        }
    }
}
