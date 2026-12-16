/**
 * Code generation for the AC language (Figure 2.14).
 * CodeGen() walks a type-checked statement AST and emits dc instructions.
 * getCode() returns everything emitted so far as one line of dc source.
 */
public class CodeGenerator {
    private final StringBuilder code = new StringBuilder();
    private String last = "";

    /** Applies the visit method that matches n's node type. */
    public void CodeGen(Node n) {
        switch (n) {
            case Assigning a -> visit(a);
            case Computing c -> visit(c);
            case SymReferencing s -> visit(s);
            case Printing p -> visit(p);
            case Converting c -> visit(c);
            case Consting c -> visit(c);
            default -> throw new IllegalStateException("no code generation for " + n.label());
        }
    }

    // pseudocode for visit(Assigning) procedure
    // procedure visit(Assigning n) {
    //     call CodeGen(n.child2)
    //     call Emit("s")
    //     call Emit(n.child1.id)
    //     call Emit("0 k")
    // end
    // }

    /** Evaluates the expression, stores it in the identifier's register, and resets precision. */
    private void visit(Assigning n) {
        CodeGen(n.child2);
        Emit("s");
        Emit(n.child1.id);
        Emit("0 k");
    }

    // pseudocode for visit(Computing) procedure
    // procedure visit(Computing n) {
    //     call CodeGen(n.child1)
    //     call CodeGen(n.child2)
    //     call Emit(n.operation)
    // end
    // }

    /** Pushes both operands, then emits + or -. */
    private void visit(Computing n) {
        CodeGen(n.child1);
        CodeGen(n.child2);
        Emit(n.op.equals("plus") ? "+" : "-");
    }

    // pseudocode for visit(SymReferencing) procedure
    // procedure visit(SymReferencing n) {
    //     call Emit("l")
    //     call Emit(n.id)
    // end
    // }

    /** Loads the identifier's register onto the stack. */
    private void visit(SymReferencing n) {
        Emit("l");
        Emit(n.id);
    }

    // pseudocode for visit(Printing) procedure
    // procedure visit(Printing n) {
    //     call Emit("l")
    //     call Emit(n.id)
    //     call Emit("p")
    //     call Emit("si")
    // end
    // }

    /** Loads and prints the identifier, then pops the stack into the unused register i. */
    private void visit(Printing n) {
        Emit("l");
        Emit(n.child.id);
        Emit("p");
        Emit("si");
    }

    // pseudocode for visit(Converting) procedure
    // procedure visit(Converting n) {
    //     call CodeGen(n.child)
    //     call Emit("5 k")
    // end
    // }

    /** int2float: pushes the integer value, then sets precision to five decimal digits. */
    private void visit(Converting n) {
        CodeGen(n.child);
        Emit("5 k");
    }

    // pseudocode for visit(Consting) procedure
    // procedure visit(Consting n) {
    //     call Emit(n.val)
    // end
    // }

    /** Pushes the literal. */
    private void visit(Consting n) {
        Emit(n.val);
    }

    /**
     * Appends s to the generated code. Instructions are separated by a space, except that
     * a register name follows "s" or "l" directly because dc reads the next character as the register.
     */
    private void Emit(String s) {
        if (code.length() > 0 && !last.equals("s") && !last.equals("l")) {
            code.append(' ');
        }
        code.append(s);
        last = s;
    }

    public String getCode() {
        return code.toString();
    }
}
