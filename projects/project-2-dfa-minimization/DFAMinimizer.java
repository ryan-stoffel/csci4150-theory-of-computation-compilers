// Ryan Stoffel
// Project 2: DFA Minimization

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DFAMinimizer {

    // Removes the S and F markers, so "0S" becomes "0" and "3F" becomes "3"
    static String stateName(String label) {
        return label.replaceAll("[SF]+$", "");
    }

    // Stops with an error message if the input table is not a valid DFA
    static void check(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }

    // Algorithm from ICA5 section 2. marked[p][q] is true when p and q are not
    // equivalent. Like ICA5, this assumes the DFA has no inaccessible states.
    static boolean[][] markPairs(int[][] delta, boolean[] accept) {
        int n = delta.length;

        // Step 1: table of all pairs, initially unmarked
        boolean[][] marked = new boolean[n][n];

        // Step 2: mark {p, q} if exactly one of them is an accept state
        for (int p = 0; p < n; p++) {
            for (int q = 0; q < n; q++) {
                marked[p][q] = accept[p] != accept[q];
            }
        }

        // Step 3: mark {p, q} if some symbol leads to a marked pair,
        // and repeat until nothing changes
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int p = 0; p < n; p++) {
                for (int q = 0; q < p; q++) {
                    for (int a = 0; a < delta[p].length; a++) {
                        if (!marked[p][q] && marked[delta[p][a]][delta[q][a]]) {
                            marked[p][q] = true;
                            marked[q][p] = true;
                            changed = true;
                        }
                    }
                }
            }
        }
        return marked;
    }

    // Takes the lines of a DFA table and returns the lines of the collapsed table
    static List<String> minimize(List<String> lines) {
        List<String[]> rows = new ArrayList<>();
        for (String line : lines) {
            if (!line.isBlank()) rows.add(line.trim().split("\\s+"));
        }
        check(rows.size() > 1, "The DFA table has no states");
        String[] header = rows.remove(0);

        int n = rows.size();
        int start = -1;
        boolean[] accept = new boolean[n];
        List<String> names = new ArrayList<>();
        for (int p = 0; p < n; p++) {
            String label = rows.get(p)[0];
            String name = stateName(label);
            String markers = label.substring(name.length());
            check(!names.contains(name), "Duplicate state: " + name);
            if (markers.contains("S")) {
                check(start == -1, "More than one start state");
                start = p;
            }
            names.add(name);
            accept[p] = markers.contains("F");
        }
        check(start != -1, "No start state");

        int[][] delta = new int[n][header.length - 1];
        for (int p = 0; p < n; p++) {
            String[] row = rows.get(p);
            check(row.length == header.length, "Wrong column count: " + row[0]);
            for (int a = 0; a < delta[p].length; a++) {
                delta[p][a] = names.indexOf(stateName(row[a + 1]));
                check(delta[p][a] != -1, "Unknown state: " + row[a + 1]);
            }
        }

        boolean[][] marked = markPairs(delta, accept);

        // Step 4: unmarked pairs are equivalent, so each state collapses
        // into the first state in the table that it is equivalent to
        int[] collapsed = new int[n];
        for (int p = 0; p < n; p++) {
            while (marked[p][collapsed[p]]) collapsed[p]++;
        }

        List<String> output = new ArrayList<>();
        output.add(String.join(" ", header));
        for (int p = 0; p < n; p++) {
            if (collapsed[p] != p) continue; // redundant row
            String row = names.get(p);
            if (collapsed[start] == p) row += "S";
            if (accept[p]) row += "F";
            for (int next : delta[p]) {
                int q = collapsed[next];
                row += " " + names.get(q) + (accept[q] ? "F" : "");
            }
            output.add(row);
        }
        return output;
    }

    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "example_dfa.txt";
        try {
            for (String line : minimize(Files.readAllLines(Path.of(file)))) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.err.println("Could not read " + file);
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid DFA: " + e.getMessage());
            System.exit(1);
        }
    }
}
