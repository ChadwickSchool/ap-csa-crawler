import java.util.List;

/**
 * The autograder.  Runs every assignment's checks and prints one report.
 * Exit code 0 when nothing failed, 1 when something did. Work you have not
 * started yet is skipped, not failed.
 *
 *     java -cp out RunAll              everything
 *     java -cp out RunAll Quest18      just that one
 */
public class RunAll {

    private static final String[][] ASSIGNMENTS = {
        {"Quest18", "Quest18Test"},
        {"Quest19", "Quest19Test"},
        {"Quest20", "Quest20Test"},
        {"Quest21", "Quest21Test"},
        {"Quest22", "Quest22Test"},
        {"Quest23", "Quest23Test"},
        {"Quest25", "Quest25Test"},
        {"Quest26", "Quest26Test"},
        {"Quest27", "Quest27Test"},
        {"Quest28", "Quest28Test"},
        {"Quest29", "Quest29Test"},
        {"Quest30", "Quest30Test"},
        {"Quest31", "Quest31Test"},
        {"Quest32", "Quest32Test"},
        {"Quest33", "Quest33Test"},
        {"Quest34", "Quest34Test"},
        {"Quest35", "Quest35Test"},
        {"Quest36", "Quest36Test"},
        {"Quest37", "Quest37Test"},
        {"Quest38", "Quest38Test"},
        {"Quest39", "Quest39Test"},
        {"Quest40", "Quest40Test"},
        {"Quest41", "Quest41Test"},
        {"Quest42", "Quest42Test"},
    };

    public static void main(String[] args) throws Exception {
        Check c = new Check();
        String only = args.length > 0 ? args[0] : null;

        for (String[] a : ASSIGNMENTS) {
            if (only != null && !only.equalsIgnoreCase(a[0])) continue;
            Class.forName(a[1]).getMethod("run", Check.class).invoke(null, c);
        }

        List<Check.Result> rs = c.results();
        if (rs.isEmpty()) {
            System.out.println("Nothing to check. Did you mean one of: "
                               + String.join(", ", names()) + "?");
            return;
        }

        String current = null;
        int earned = 0, available = 0, failures = 0, skipped = 0;
        for (Check.Result r : rs) {
            if (!r.assignment.equals(current)) {
                current = r.assignment;
                System.out.println();
                System.out.println(current);
                System.out.println("-".repeat(current.length()));
            }
            if (r.skipped) {
                System.out.printf("  ....  %-38s %s%n", r.item, r.detail);
                if (r.points > 0) skipped++;
                continue;
            }
            available += r.points;
            if (r.passed && r.points == 0) {
                System.out.printf("  PASS  %-38s extra%n", r.item);
            } else if (r.passed) {
                earned += r.points;
                System.out.printf("  PASS  %-38s %d pts%n", r.item, r.points);
            } else if (r.points == 0) {
                System.out.printf("  TRY   %-38s extra%n", r.item);
                System.out.println("              " + r.detail);
            } else {
                failures++;
                System.out.printf("  FAIL  %-38s %d pts%n", r.item, r.points);
                System.out.println("              " + r.detail);
            }
        }

        System.out.println();
        System.out.println("=".repeat(62));
        if (available > 0) {
            System.out.println("Machine-checked points: " + earned + " of " + available
                               + " on the work you have started.");
        }
        if (skipped > 0) {
            System.out.println(skipped + " assignment" + (skipped == 1 ? "" : "s")
                               + " not started yet, so not counted.");
        }
        System.out.println("This is not your grade. Points for naming, comments and the log are"
                           + " read by a person.");
        System.out.println("=".repeat(62));

        if (failures > 0) System.exit(1);
    }

    private static String[] names() {
        String[] n = new String[ASSIGNMENTS.length];
        for (int i = 0; i < n.length; i++) n[i] = ASSIGNMENTS[i][0];
        return n;
    }
}
