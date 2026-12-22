/** Quest 19: Two Ways to Make a Monster, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest19Test extends ClassCheck {
    static final String TWO = "public\\s+Monster\\s*\\(\\s*String\\s+\\w+\\s*,\\s*int\\s+\\w+\\s*\\)";
    static final String ONE = "public\\s+Monster\\s*\\(\\s*String\\s+\\w+\\s*\\)";

    public static void run(Check c) {
        c.begin("Quest 19: Two Ways to Make a Monster");
        Class<?> m = find("Monster");
        if (!started("mine/Monster") || m == null || ctor(m, String.class, int.class) == null) { c.skip("all checks", 6, "not started"); } else {
            row(c, "new Monster(\"Bat\", 4): the name, row 0 and column 0", 1, () -> {
                Object b = make(m, "Bat", 4);
                expect(str(b, "getName"), "Bat", label(b) + ".getName()");
                expect(num(b, "getRow"), 0, label(b) + ".getRow()");
                expect(num(b, "getCol"), 0, label(b) + ".getCol()");
            });
            row(c, "the attack is 1 + level / 2, levels 1 to 10", 1, () -> {
                for (int lv = 1; lv <= 10; lv++) { Object b = make(m, "Bat", lv); expect(num(b, "getAttack"), 1 + lv / 2, label(b) + ".getAttack()"); }
            });
            row(c, "health starts full at every level", 1, () -> {
                for (int lv = 1; lv <= 10; lv++) { Object b = make(m, "Bat", lv); expect(num(b, "getHealth"), num(b, "getMaxHealth"), label(b) + ".getHealth() against its getMaxHealth()"); }
            });
            row(c, "the two-value constructor starts with this(...)", 1, () -> {
                String body = body(code("mine/Monster"), TWO).trim();
                must(!body.isEmpty(), "could not find  public Monster(String ..., int ...)  in src/mine/Monster.java");
                must(body.startsWith("this("), "the first statement of Monster(String, int) should call the five-value constructor with this(...)");
            });
            row(c, "Yours: health stays from 2 to 20 at levels 1 to 10", 1, () -> {
                for (int lv = 1; lv <= 10; lv++) { Object b = make(m, "Bat", lv); int hp = num(b, "getHealth"); must(hp >= 2 && hp <= 20, label(b) + ".getHealth() gave " + hp + ". Your formula must stay from 2 to 20."); }
            });
            row(c, "Yours: health never drops as the level goes up, and level 10 has more than level 1", 1, () -> {
                int before = num(make(m, "Bat", 1), "getHealth"), first = before;
                for (int lv = 2; lv <= 10; lv++) {
                    int hp = num(make(m, "Bat", lv), "getHealth");
                    must(hp >= before, "level " + lv + " has health " + hp + ", less than level " + (lv - 1) + "'s " + before);
                    before = hp;
                }
                must(before > first, "level 10 has health " + before + ", no more than level 1's " + first);
            });
        }
        c.begin("Quest 19 challenge: Level One");
        if (m == null || ctor(m, String.class) == null) { c.skip("all checks", 0, "not started"); } else {
            row(c, "new Monster(\"Imp\"): the name, the attack of level 1, row 0", 0, () -> {
                Object x = make(m, "Imp");
                expect(str(x, "getName"), "Imp", label(x) + ".getName()");
                expect(num(x, "getAttack"), 1, label(x) + ".getAttack()");
                expect(num(x, "getRow"), 0, label(x) + ".getRow()");
            });
            row(c, "the same health as new Monster(\"Imp\", 1)", 0, () -> {
                Object x = make(m, "Imp"), y = make(m, "Imp", 1);
                expect(num(x, "getHealth"), num(y, "getHealth"), label(x) + ".getHealth() against " + label(y) + ".getHealth()");
            });
            row(c, "it starts with this(...)", 0, () -> must(body(code("mine/Monster"), ONE).trim().startsWith("this("), "the first statement of Monster(String) should be a call with this(...)"));
        }
    }
}
