/** Quest 35: High Scores, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest35Test extends ClassCheck {
    static final int[][] CASES = { { 40, 120, 75, 10, 99 }, { 5, 5, 3, 9, 3 }, { 9, 8, 7 }, { 1, 2, 3, 4 }, { 42 }, {} };

    static void sorts(String method) throws Exception {
        for (int[] in : CASES) {
            int[] a = in.clone(), want = in.clone();
            java.util.Arrays.sort(want);
            for (int i = 0; i < want.length / 2; i++) { int t = want[i]; want[i] = want[want.length - 1 - i]; want[want.length - 1 - i] = t; }
            objS(need("Scores"), method, arg(a));
            must(java.util.Arrays.equals(a, want), "Scores." + method + "(" + show(in) + ") left " + show(a) + ", expected " + show(want));
        }
    }

    public static void run(Check c) {
        c.begin("Quest 35: High Scores");
        Class<?> k = find("Scores");
        if (!started("mine/Scores")) { c.skip("all checks", 7, "not started"); } else {
            String code = code("mine/Scores");
            row(c, "selectionSort puts the highest first", 1, () -> sorts("selectionSort"));
            row(c, "selectionSort finds the best of the rest, then swaps it into place", 1, () -> {
                String b = body(code, "static\\s+void\\s+selectionSort\\s*\\(");
                must(b.split("for\\s*\\(").length - 1 >= 2, "selectionSort needs a loop inside a loop");
                must(b.matches("(?s).*=\\s*\\w+\\s*\\[\\s*\\w+\\s*\\]\\s*;.*\\w+\\s*\\[\\s*\\w+\\s*\\]\\s*=\\s*\\w+\\s*\\[\\s*\\w+\\s*\\]\\s*;.*"), "selectionSort needs a swap through a holding variable");
            });
            row(c, "insertionSort puts the highest first", 1, () -> sorts("insertionSort"));
            row(c, "insertionSort shifts with an inner while loop", 1, () -> {
                String b = body(code, "static\\s+void\\s+insertionSort\\s*\\(");
                must(b.contains("while"), "insertionSort's inner loop should be a while that shifts each score along until the moving one fits");
                must(b.matches("(?s).*\\w+\\s*\\[\\s*\\w+\\s*\\+\\s*1\\s*\\]\\s*=.*"), "insertionSort should shift with something like  scores[j + 1] = scores[j];");
            });
            row(c, "neither sort uses Arrays.sort or a second array", 1, () -> {
                must(!code.contains("Arrays.sort") && !code.contains("Collections"), "Scores uses a library sort");
                for (String m : new String[] { "selectionSort", "insertionSort" }) must(!body(code, "static\\s+void\\s+" + m + "\\s*\\(").contains("new int"), m + " makes a second array. Sort in place.");
            });
            row(c, "Yours: score(gold, steps, monsters, health) is never negative, and more gold never lowers it", 1, () -> {
                for (int g = 0; g <= 6; g++) for (int st : new int[] { 0, 40, 300 }) for (int m = 0; m <= 8; m += 4) for (int h : new int[] { 0, 10 }) {
                    int s1 = numS(need("Scores"), "score", g, st, m, h), s2 = numS(need("Scores"), "score", g + 1, st, m, h);
                    must(s1 >= 0, "Scores.score(" + g + ", " + st + ", " + m + ", " + h + ") is " + s1);
                    must(s2 >= s1, "one more gold lowered the score: score(" + g + ", " + st + ", " + m + ", " + h + ") is " + s1 + " and score(" + (g + 1) + ", ...) is " + s2);
                }
            });
            row(c, "Yours: the score depends on at least two of the four", 1, () -> {
                int base = numS(need("Scores"), "score", 3, 100, 4, 8), moved = 0;
                if (numS(need("Scores"), "score", 6, 100, 4, 8) != base) moved++;
                if (numS(need("Scores"), "score", 3, 400, 4, 8) != base) moved++;
                if (numS(need("Scores"), "score", 3, 100, 9, 8) != base) moved++;
                if (numS(need("Scores"), "score", 3, 100, 4, 1) != base) moved++;
                must(moved >= 2, "only " + moved + " of gold, steps, monsters and health change the score. Use at least two.");
            });
        }
        c.begin("Quest 35 challenge: Your Rank");
        if (!hasMethod(k, "rankOf")) { c.skip("all checks", 0, "not started"); } else {
            int[] sorted = { 120, 99, 75, 75, 40 };
            int[][] cases = { { 130, 1 }, { 99, 2 }, { 80, 3 }, { 75, 3 }, { 10, 6 } };
            for (int[] x : cases) row(c, "rankOf({120, 99, 75, 75, 40}, " + x[0] + ") is " + x[1], 0, () -> expect(numS(need("Scores"), "rankOf", arg(sorted)[0], x[0]), x[1], "Scores.rankOf({120, 99, 75, 75, 40}, " + x[0] + ")"));
        }
    }
}
