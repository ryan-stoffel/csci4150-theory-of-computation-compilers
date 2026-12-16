// Ryan Stoffel

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ICA4 {
    enum Type { INTEGER, DECIMAL, STRING }

    // Integer: add, Decimal: subtract, String: concatenate.
    static String myAdd(String a, String b, Type type) {
        return switch (type) {
            case INTEGER -> new BigInteger(a).add(new BigInteger(b)).toString();
            case DECIMAL -> plain(new BigDecimal(a).subtract(new BigDecimal(b)));
            case STRING -> a + b;
        };
    }

    // Integer: multiply, Decimal: divide truncated to four places,
    // String: characters in both, without duplicates.
    static String myMultiply(String a, String b, Type type) {
        return switch (type) {
            case INTEGER ->
                new BigInteger(a).multiply(new BigInteger(b)).toString();
            case DECIMAL -> plain(new BigDecimal(a)
                .divide(new BigDecimal(b), 4, RoundingMode.DOWN));
            case STRING -> a.chars().distinct()
                .filter(c -> b.indexOf(c) >= 0)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint,
                    StringBuilder::append)
                .toString();
        };
    }

    // Integer and Decimal: replicate three times, String: scramble words.
    static String myAsterate(String a, Type type) {
        return switch (type) {
            case INTEGER, DECIMAL -> replicate(a);
            case STRING -> {
                List<String> words =
                    new ArrayList<>(List.of(a.trim().split("\\s+")));
                // Seeded by the input so a string always scrambles the same way.
                Collections.shuffle(words, new Random(a.hashCode()));
                yield String.join(" ", words);
            }
        };
    }

    // Repeats the digits on each side of the decimal point: 21.32 -> 212121.323232
    static String replicate(String a) {
        BigDecimal d = new BigDecimal(a).stripTrailingZeros();
        String[] parts = d.abs().toPlainString().split("\\.");
        String s = parts[0].repeat(3)
            + (parts.length > 1 ? "." + parts[1].repeat(3) : "");
        return plain(new BigDecimal(d.signum() < 0 ? "-" + s : s));
    }

    static String plain(BigDecimal d) {
        return d.stripTrailingZeros().toPlainString();
    }

    static List<List<String>> matrixAdd(List<List<String>> a,
            List<List<String>> b, Type type) {
        if (a.size() != b.size() || a.get(0).size() != b.get(0).size()) {
            throw new IllegalArgumentException("Add needs matching dimensions");
        }
        List<List<String>> c = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            List<String> row = new ArrayList<>();
            for (int j = 0; j < a.get(0).size(); j++) {
                row.add(myAdd(a.get(i).get(j), b.get(i).get(j), type));
            }
            c.add(row);
        }
        return c;
    }

    static List<List<String>> matrixMultiply(List<List<String>> a,
            List<List<String>> b, Type type) {
        if (a.get(0).size() != b.size()) {
            throw new IllegalArgumentException(
                "Multiply needs a's width to match b's height");
        }
        List<List<String>> c = new ArrayList<>();
        for (int i = 0; i < a.size(); i++) {
            List<String> row = new ArrayList<>();
            for (int j = 0; j < b.get(0).size(); j++) {
                String sum = myMultiply(a.get(i).get(0), b.get(0).get(j), type);
                for (int k = 1; k < b.size(); k++) {
                    sum = myAdd(sum,
                        myMultiply(a.get(i).get(k), b.get(k).get(j), type), type);
                }
                row.add(sum);
            }
            c.add(row);
        }
        return c;
    }

    // Splits a square matrix into blocks [A B; C D] and applies the
    // block formula recursively until the blocks are 1x1.
    static List<List<String>> matrixAsterate(List<List<String>> m, Type type) {
        int n = m.size();
        if (n != m.get(0).size()) {
            throw new IllegalArgumentException("Asterate needs a square matrix");
        }
        if (n == 1) {
            return List.of(List.of(myAsterate(m.get(0).get(0), type)));
        }
        int k = n / 2;
        List<List<String>> a = block(m, 0, k, 0, k);
        List<List<String>> b = block(m, 0, k, k, n);
        List<List<String>> c = block(m, k, n, 0, k);
        List<List<String>> d = block(m, k, n, k, n);
        List<List<String>> aStar = matrixAsterate(a, type);
        List<List<String>> dStar = matrixAsterate(d, type);

        // (A + BD*C)*
        List<List<String>> topLeft = matrixAsterate(matrixAdd(a,
            matrixMultiply(matrixMultiply(b, dStar, type), c, type), type), type);
        // (D + CA*B)*
        List<List<String>> bottomRight = matrixAsterate(matrixAdd(d,
            matrixMultiply(matrixMultiply(c, aStar, type), b, type), type), type);
        // (A + BD*C)*BD*
        List<List<String>> topRight = matrixMultiply(
            matrixMultiply(topLeft, b, type), dStar, type);
        // (D + CA*B)*CA*
        List<List<String>> bottomLeft = matrixMultiply(
            matrixMultiply(bottomRight, c, type), aStar, type);

        List<List<String>> result = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            List<String> row = new ArrayList<>(topLeft.get(i));
            row.addAll(topRight.get(i));
            result.add(row);
        }
        for (int i = 0; i < n - k; i++) {
            List<String> row = new ArrayList<>(bottomLeft.get(i));
            row.addAll(bottomRight.get(i));
            result.add(row);
        }
        return result;
    }

    static List<List<String>> block(List<List<String>> m,
            int r0, int r1, int c0, int c1) {
        List<List<String>> out = new ArrayList<>();
        for (int i = r0; i < r1; i++) {
            out.add(new ArrayList<>(m.get(i).subList(c0, c1)));
        }
        return out;
    }

    static String show(String s, Type type) {
        return type == Type.STRING ? "'" + s + "'" : s;
    }

    static void print(String label, List<List<String>> m, Type type) {
        System.out.println(label + " =");
        int[] widths = new int[m.get(0).size()];
        for (List<String> row : m) {
            for (int j = 0; j < row.size(); j++) {
                widths[j] = Math.max(widths[j], show(row.get(j), type).length());
            }
        }
        for (List<String> row : m) {
            StringBuilder line = new StringBuilder("  [ ");
            for (int j = 0; j < row.size(); j++) {
                line.append(String.format("%-" + widths[j] + "s ",
                    show(row.get(j), type)));
            }
            System.out.println(line.append("]"));
        }
    }

    static void demo(Type type, String x, String y, String z,
            List<List<String>> a, List<List<String>> b) {
        System.out.println("===== " + type + " =====");
        System.out.println(show(x, type) + " + " + show(y, type) + " = "
            + show(myAdd(x, y, type), type));
        System.out.println(show(x, type) + " · " + show(y, type) + " = "
            + show(myMultiply(x, y, type), type));
        System.out.println(show(z, type) + "* = "
            + show(myAsterate(z, type), type));
        print("A", a, type);
        print("B", b, type);
        print("A + B", matrixAdd(a, b, type), type);
        print("A · B", matrixMultiply(a, b, type), type);
        print("A*", matrixAsterate(a, type), type);
        System.out.println();
    }

    public static void main(String[] args) {
        demo(Type.INTEGER, "5", "4", "5",
            List.of(List.of("5", "2"), List.of("1", "3")),
            List.of(List.of("4", "1"), List.of("2", "6")));
        demo(Type.DECIMAL, "5.2", "4.1", "21.32",
            List.of(List.of("5.2", "4.1"), List.of("2.5", "1.5")),
            List.of(List.of("4.1", "1.2"), List.of("0.5", "2.0")));
        demo(Type.STRING, "my bonnie lies ", "over the sea",
            "oh bring back my bonnie to me",
            List.of(List.of("my bonnie ", "lies over"),
                List.of("the ocean", "oh bring back")),
            List.of(List.of("over the sea", "my bonnie"),
                List.of("to me", "back to me")));
    }
}
