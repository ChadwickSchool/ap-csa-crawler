/** Quest 28: The Report Again, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest28Test extends ClassCheck {
    static final int[][] CASES = { { 3, 0, 4, 6, 0 }, { 0 }, { 2, 2, 2, 3 }, { 1, 9, 1 }, { 7, 0, 0, 0 } };
    static final int[] HITS = { 3, 0, 4, 3, 1 }, TOTAL = { 13, 0, 9, 11, 7 }, BIG = { 6, 0, 3, 9, 7 };
    static final double[] AVG = { 2.6, 0.0, 2.25, 11.0 / 3, 1.75 };

    public static void run(Check c) {
        c.begin("Quest 28: The Report Again");
        Class<?> r = find("Report");
        if (!started("mine/Report")) { c.skip("all checks", 7, "not started"); } else {
            row(c, "hits counts the swings above 0", 1, () -> { for (int i = 0; i < CASES.length; i++) expect(numS(need("Report"), "hits", arg(CASES[i])), HITS[i], "Report.hits(" + show(CASES[i]) + ")"); });
            row(c, "total adds them all", 1, () -> { for (int i = 0; i < CASES.length; i++) expect(numS(need("Report"), "total", arg(CASES[i])), TOTAL[i], "Report.total(" + show(CASES[i]) + ")"); });
            row(c, "biggest, wherever it is, without Math.max", 1, () -> {
                for (int i = 0; i < CASES.length; i++) expect(numS(need("Report"), "biggest", arg(CASES[i])), BIG[i], "Report.biggest(" + show(CASES[i]) + ")");
                must(!code("mine/Report").contains("Math.max"), "Report uses Math.max, which is not on the AP Quick Reference");
            });
            row(c, "average is a double: total over the number of swings", 1, () -> {
                for (int i = 0; i < CASES.length; i++) {
                    Object v = objS(need("Report"), "average", arg(CASES[i]));
                    must(v instanceof Double, "Report.average must return a double");
                    must(Math.abs((Double) v - AVG[i]) < 0.01, "Report.average(" + show(CASES[i]) + ") gave " + v + ", expected about " + AVG[i]);
                }
            });
            row(c, "one indexed for and one enhanced for among the four", 1, () -> {
                String k = code("mine/Report");
                must(k.matches("(?s).*for\\s*\\(\\s*int\\s+\\w+\\s*=.*"), "no indexed for loop, as in  for (int i = 0; i < swings.length; i++)");
                must(k.matches("(?s).*for\\s*\\(\\s*int\\s+\\w+\\s*:.*"), "no enhanced for loop, as in  for (int s : swings)");
            });
            row(c, "Yours: verdict(average) gives at least three verdicts, each one range of averages", 1, () -> {
                java.util.List<String> order = new java.util.ArrayList<>();
                for (int t = 0; t <= 95; t++) {
                    String v = strS(need("Report"), "verdict", t / 10.0);
                    must(v != null && !v.isEmpty(), "Report.verdict(" + t / 10.0 + ") gave " + show(v));
                    if (order.isEmpty() || !order.get(order.size() - 1).equals(v)) {
                        must(!order.contains(v), "the verdict " + show(v) + " comes back at " + t / 10.0 + " after a different one");
                        order.add(v);
                    }
                }
                must(order.size() >= 3, "averages from 0 to 9.5 give only " + order.size() + " verdicts. Make at least three.");
            });
            row(c, "Yours: every verdict is one line of at most 60 characters", 1, () -> {
                for (int t = 0; t <= 95; t++) { String v = strS(need("Report"), "verdict", t / 10.0); must(v.length() <= 60 && !v.contains("\n"), "Report.verdict(" + t / 10.0 + ") is " + v.length() + " characters. At most 60, on one line."); }
            });
        }
        c.begin("Quest 28 challenge: The Weakest Hit Again");
        if (!hasMethod(r, "smallestHit")) { c.skip("all checks", 0, "not started"); } else {
            int[][] in = { { 3, 0, 4, 6, 0 }, { 0, 0 }, { 0, 7, 2 } };
            int[] want = { 3, -1, 2 };
            for (int i = 0; i < in.length; i++) { int k = i; row(c, "smallestHit(" + show(in[k]) + ") is " + want[k], 0, () -> expect(numS(need("Report"), "smallestHit", arg(in[k])), want[k], "Report.smallestHit(" + show(in[k]) + ")")); }
        }
    }
}
