import java.nio.file.Files;
import java.nio.file.Path;

/** Quest 41: The Play Log, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest41Test extends ClassCheck {
    static final String LOG_A = "// turn level row col health event\n1 1 1 2 10 move\n2 1 1 3 10 hit\n3 1 1 3 8 hurt\n4 1 1 4 8 loot\n5 2 1 1 8 level\n6 2 2 1 7 hurt\n7 2 2 2 7 move\n";
    static final String LOG_B = "// turn level row col health event\n1 1 1 2 10 move\n2 1 1 3 10 move\n3 2 1 1 10 level\n4 3 1 1 10 level\n5 3 1 2 4 hurt\n6 3 1 3 4 loot\n7 3 1 4 4 loot\n8 3 1 5 4 move\n9 3 1 6 4 won\n";

    static String temp(String text) throws Exception { Path p = Files.createTempFile("playlog", ".txt"); Files.writeString(p, text); p.toFile().deleteOnExit(); return p.toString(); }
    static Object log(String text, String name) throws Exception { Object l = make(need("PlayLog"), temp(text)); name(l, name); return l; }

    public static void run(Check c) {
        c.begin("Quest 41: The Play Log");
        Class<?> k = find("PlayLog");
        if (!started("mine/PlayLog")) { c.skip("all checks", 6, "not started"); } else {
            row(c, "new PlayLog(path) reads every line but the comment: turns()", 1, () -> { expect(num(log(LOG_A, "a log of 7 turns"), "turns"), 7, "turns() on a log of 7 turns and a comment"); expect(num(log(LOG_B, "a log of 9 turns"), "turns"), 9, "turns() on a log of 9 turns"); });
            row(c, "count(event) counts the lines with that last word", 1, () -> {
                Object a = log(LOG_A, "the first log");
                expect(num(a, "count", "hurt"), 2, label(a) + ".count(\"hurt\")");
                expect(num(a, "count", "won"), 0, label(a) + ".count(\"won\")");
                expect(num(log(LOG_B, "the second log"), "count", "loot"), 2, "the second log's count(\"loot\")");
            });
            row(c, "deepestLevel() is the biggest level number", 1, () -> { expect(num(log(LOG_A, "the first log"), "deepestLevel"), 2, "the first log's deepestLevel()"); expect(num(log(LOG_B, "the second log"), "deepestLevel"), 3, "the second log's deepestLevel()"); });
            row(c, "the lines are kept in a private ArrayList<String>, read with Scanner and File", 1, () -> {
                boolean list = false;
                for (java.lang.reflect.Field f : fields(need("PlayLog"), false)) { must(java.lang.reflect.Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private"); if (f.getType() == java.util.ArrayList.class) list = true; }
                must(list, "PlayLog needs a private ArrayList<String> of the lines");
                must(code("mine/PlayLog").matches("(?s).*new\\s+Scanner\\s*\\(\\s*new\\s+File\\s*\\(.*"), "read the file with  new Scanner(new File(path))");
            });
            row(c, "Yours: yourQuestion() is a question about a game, at most 80 characters", 1, () -> {
                String q = strS(need("PlayLog"), "yourQuestion");
                must(q != null && q.trim().endsWith("?") && q.length() <= 80 && q.length() >= 10, "PlayLog.yourQuestion() gave " + show(q) + ". A question, ending in ?, at most 80 characters.");
            });
            row(c, "Yours: yourAnswer() works it out: two different logs, two different answers", 1, () -> {
                String a = str(log(LOG_A, "the first log"), "yourAnswer"), b = str(log(LOG_B, "the second log"), "yourAnswer");
                must(a != null && !a.isEmpty() && a.length() <= 80, "yourAnswer() on the first log gave " + show(a) + ". At most 80 characters.");
                must(b != null && !a.equals(b), "yourAnswer() gave " + show(a) + " on both logs. Work the answer out from the lines.");
            });
        }
        c.begin("Quest 41 challenge: The Closest Call");
        if (!hasMethod(k, "lowestHealth")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "lowestHealth() is the smallest health in the log", 0, () -> { expect(num(log(LOG_A, "the first log"), "lowestHealth"), 7, "the first log's lowestHealth()"); expect(num(log(LOG_B, "the second log"), "lowestHealth"), 4, "the second log's lowestHealth()"); });
        }
    }
}
