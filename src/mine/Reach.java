package mine;   // Leave this line.

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

/*
 * GIVEN for Quest 42. Do not change this file: you trace it. You never write a recursive method.
 * The checker runs these same methods on your own level and compares with what you wrote in my/trace42.txt.
 */
public class Reach {
    private static int calls = 0;

    /**
     * Run this file (F5, Run this file) with a breakpoint on the first line of canReach. It reads my/level.txt, starts
     * canReach at your @, then runs digits, fold and search once each. It prints nothing but Done: the answers are
     * yours to find in the debugger.
     */
    public static void main(String[] args) throws FileNotFoundException {
        Scanner file = new Scanner(new File("my/level.txt"));
        ArrayList<String> rows = new ArrayList<String>();
        while (file.hasNext()) {
            String line = file.nextLine().trim();
            if (line.length() > 0 && !line.substring(0, 1).equals("/")) {
                rows.add(line);
            }
        }
        file.close();
        String[] level = new String[rows.size()];
        int startRow = 0;
        int startCol = 0;
        for (int r = 0; r < level.length; r++) {
            level[r] = rows.get(r);
            if (level[r].indexOf("@") >= 0) {
                startRow = r;
                startCol = level[r].indexOf("@");
            }
        }
        resetCalls();
        boolean found = canReach(grid(level), startRow, startCol);
        int howMany = digits(40712);
        String folded = fold("crawl");
        int[] sorted = { 2, 5, 8, 12, 16, 23, 38, 56, 72, 91 };
        search(sorted, 45, 0, sorted.length - 1);
        System.out.println();
        System.out.println("Done.");
    }

    /**
     * True when the door (+) can be reached from row, col without going through a wall.
     * Each square it visits is marked "v" so it is never visited twice.
     * The order it tries: up, right, down, left. || stops at the first true.
     */
    public static boolean canReach(String[][] map, int row, int col) {
        calls++;
        if (row < 0 || row >= map.length || col < 0 || col >= map[0].length) {
            return false;
        }
        String tile = map[row][col];
        if (tile.equals("+")) {
            return true;
        }
        if (tile.equals("#") || tile.equals("v")) {
            return false;
        }
        map[row][col] = "v";
        return canReach(map, row - 1, col) || canReach(map, row, col + 1) || canReach(map, row + 1, col) || canReach(map, row, col - 1);
    }

    public static int getCalls() {
        return calls;
    }

    public static void resetCalls() {
        calls = 0;
    }

    /** Your level, from rows of text, as the 2D array canReach walks. */
    public static String[][] grid(String[] rows) {
        String[][] map = new String[rows.length][rows[0].length()];
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[0].length(); c++) {
                map[r][c] = rows[r].substring(c, c + 1);
            }
        }
        return map;
    }

    /** How many digits n has. */
    public static int digits(int n) {
        if (n < 10) {
            return 1;
        }
        return 1 + digits(n / 10);
    }

    /** A String built from both ends of s. */
    public static String fold(String s) {
        if (s.length() <= 1) {
            return s;
        }
        return s.substring(s.length() - 1) + fold(s.substring(1, s.length() - 1)) + s.substring(0, 1);
    }

    /** Recursive binary search for target in the sorted array, between low and high. Step through it to see each middle value it checks. */
    public static int search(int[] sorted, int target, int low, int high) {
        if (low > high) {
            return -1;
        }
        int mid = (low + high) / 2;
        int looked = sorted[mid];
        if (sorted[mid] == target) {
            return mid;
        } else if (sorted[mid] < target) {
            return search(sorted, target, mid + 1, high);
        }
        return search(sorted, target, low, mid - 1);
    }
}
