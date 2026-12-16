/**
 * Type analysis for the AC language (Figure 2.12).
 * check() walks a statement's AST bottom-up and applies the matching visit method.
 * Identifier types come from the CC #3 symbol table.
 */
public class TypeChecker {
    private final SymbolTable symbols;

    public TypeChecker(SymbolTable symbols) {
        this.symbols = symbols;
    }

    /** Type checks the children of n, then n itself. */
    public void check(Node n) {
        for (Node child : n.children()) {
            check(child);
        }
        switch (n) {
            case Computing c -> visit(c);
            case Assigning a -> visit(a);
            case SymReferencing s -> visit(s);
            case IntConsting i -> visit(i);
            case FloatConsting f -> visit(f);
            default -> { } // print and int2float need no checking
        }
    }

    // pseudocode for visit(Computing) procedure
    // procedure visit(Computing n) {
    //     n.type <- Consistent(n.child1, n.child2)
    // end
    // }

    /** plus and minus: the result type is the more general type of the two operands. */
    private void visit(Computing n) {
        n.type = Consistent(n);
    }

    // pseudocode for visit(Assigning) procedure
    // procedure visit(Assigning n) {
    //     n.type <- Convert(n.child2, n.child1.type)
    // end
    // }

    /** The value assigned must convert to the declared type of the identifier. */
    private void visit(Assigning n) {
        n.child2 = Convert(n.child2, n.child1.type);
        n.type = n.child2.type;
    }

    // pseudocode for visit(SymReferencing) procedure
    // procedure visit(SymReferencing n) {
    //     n.type <- LookupSymbol(n.id)
    // end
    // }

    /** An identifier has the type it was declared with. */
    private void visit(SymReferencing n) {
        n.type = symbols.LookupSymbol(n.id);
        if (n.type == null) {
            error("undeclared identifier '" + n.id + "'");
        }
    }

    // pseudocode for visit(IntConsting) procedure
    // procedure visit(IntConsting n) {
    //     n.type <- integer
    // end
    // }

    private void visit(IntConsting n) {
        n.type = SymbolTable.Type.INTEGER;
    }

    // pseudocode for visit(FloatConsting) procedure
    // procedure visit(FloatConsting n) {
    //     n.type <- float
    // end
    // }

    private void visit(FloatConsting n) {
        n.type = SymbolTable.Type.FLOAT;
    }

    // pseudocode for Consistent function
    // function Consistent(c1, c2) returns type {
    //     m <- Generalize(c1.type, c2.type)
    //     call Convert(c1, m)
    //     call Convert(c2, m)
    //     return(m)
    // end
    // }

    /**
     * Converts both children of n to their common type and returns it.
     * Takes the parent node because Java cannot replace a child through a parameter.
     */
    private SymbolTable.Type Consistent(Computing n) {
        SymbolTable.Type m = Generalize(n.child1.type, n.child2.type);
        n.child1 = Convert(n.child1, m);
        n.child2 = Convert(n.child2, m);
        return m;
    }

    // pseudocode for Generalize function
    // function Generalize(t1, t2) returns type {
    //     if (t1 = float or t2 = float) {
    //         ans <- float
    //     } else {
    //         ans <- integer
    //     }
    //     return(ans)
    // end
    // }

    /** Returns float if either type is float, otherwise integer. */
    private SymbolTable.Type Generalize(SymbolTable.Type t1, SymbolTable.Type t2) {
        SymbolTable.Type ans;
        if (t1 == SymbolTable.Type.FLOAT || t2 == SymbolTable.Type.FLOAT) {
            ans = SymbolTable.Type.FLOAT;
        } else {
            ans = SymbolTable.Type.INTEGER;
        }
        return ans;
    }

    // pseudocode for Convert procedure
    // procedure Convert(n, t) {
    //     if (n.type = float and t = integer) {
    //         call error("Illegal type conversion")
    //     } else {
    //         if (n.type = integer and t = float) {
    //             replace node n by convert-to-float of node n
    //         } else {
    //             nothing needed
    //         }
    //     }
    // end
    // }

    /** Returns the node to use in place of n: n itself, or n wrapped in int2float. */
    private Node Convert(Node n, SymbolTable.Type t) {
        if (n.type == SymbolTable.Type.FLOAT && t == SymbolTable.Type.INTEGER) {
            error("Illegal type conversion from float to integer");
        } else if (n.type == SymbolTable.Type.INTEGER && t == SymbolTable.Type.FLOAT) {
            return new Converting(n);
        }
        return n;
    }

    private static void error(String message) {
        throw new RuntimeException("SemanticError: " + message);
    }
}
