/**
 * Symbol table for the AC language (Figure 2.10).
 * Each identifier is one letter, so the table is an array indexed by that letter.
 * A null entry means the identifier has not been declared.
 */
public class SymbolTable {
    public enum Type { FLOAT, INTEGER }

    // f, i, and p are keywords, which leaves the 23 identifiers of Figure 2.11.
    private static final String IDENTIFIERS = "abcdeghjklmnoqrstuvwxyz";
    private static final int ROWS = 8;
    private static final int COLUMNS = 3;

    private final Type[] table = new Type['z' - 'a' + 1];

    // pseudocode for visit procedure
    // procedure visit(SymDeclaring n) {
    //     if (n.getType() = floatdcl) {
    //         call EnterSymbol(n.getId(), float)
    //     } else {
    //         call EnterSymbol(n.getId(), integer)
    //     }
    // end
    // }

    /** Records the identifier declared by node n. */
    public void visit(SymDeclaring n) {
        if (n.getType() == Token.TYPE.FLOATDCL) {
            EnterSymbol(n.getId(), Type.FLOAT);
        } else {
            EnterSymbol(n.getId(), Type.INTEGER);
        }
    }

    // pseudocode for EnterSymbol procedure
    // procedure EnterSymbol(name, type) {
    //     if (SymbolTable[name] = null) {
    //         SymbolTable[name] <- type
    //     } else {
    //         call error("duplicate declaration")
    //     }
    // end
    // }

    /** Adds name to the table, or reports an error if it was already declared. */
    private void EnterSymbol(String name, Type type) {
        if (LookupSymbol(name) == null) {
            table[index(name)] = type;
        } else {
            error("duplicate declaration of '" + name + "'");
        }
    }

    // pseudocode for LookupSymbol function
    // function LookupSymbol(name) returns type {
    //     return(SymbolTable[name])
    // end
    // }

    /** Returns the declared type of name, or null if it was not declared. */
    public Type LookupSymbol(String name) {
        return table[index(name)];
    }

    /** Prints every identifier and its type in the layout of Figure 2.11. */
    public void print() {
        for (int col = 0; col < COLUMNS; col++) {
            System.out.printf("%-8s%-10s", "Symbol", "Type");
        }
        System.out.println();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int i = row + col * ROWS;
                if (i < IDENTIFIERS.length()) {
                    String name = IDENTIFIERS.substring(i, i + 1);
                    String type = String.valueOf(LookupSymbol(name)).toLowerCase();
                    System.out.printf("%-8s%-10s", name, type);
                }
            }
            System.out.println();
        }
    }

    private static int index(String name) {
        return name.charAt(0) - 'a';
    }

    private static void error(String message) {
        throw new RuntimeException("SemanticError: " + message);
    }
}
