/**
 * AST nodes for AC statements (Figure 2.13).
 * type starts as null and is filled in by TypeChecker.
 * label() is the text printed for the node, children() are the nodes below it.
 */
public abstract class Node {
    SymbolTable.Type type;

    abstract String label();

    Node[] children() {
        return new Node[0];
    }
}

// plus or minus. child1 and child2 can be replaced by int2float nodes during type checking.
class Computing extends Node {
    final String op;
    Node child1;
    Node child2;

    Computing(String op, Node child1, Node child2) {
        this.op = op;
        this.child1 = child1;
        this.child2 = child2;
    }

    String label() {
        return op;
    }

    Node[] children() {
        return new Node[] { child1, child2 };
    }
}

// id = expression. child2 can be replaced by an int2float node during type checking.
class Assigning extends Node {
    final SymReferencing child1;
    Node child2;

    Assigning(SymReferencing child1, Node child2) {
        this.child1 = child1;
        this.child2 = child2;
    }

    String label() {
        return "assign";
    }

    Node[] children() {
        return new Node[] { child1, child2 };
    }
}

// print id
class Printing extends Node {
    final SymReferencing child;

    Printing(SymReferencing child) {
        this.child = child;
    }

    String label() {
        return "print";
    }

    Node[] children() {
        return new Node[] { child };
    }
}

// A use of an identifier.
class SymReferencing extends Node {
    final String id;

    SymReferencing(String id) {
        this.id = id;
    }

    String label() {
        return "id " + id;
    }
}

// A literal. val is the number exactly as written in the source.
abstract class Consting extends Node {
    final String val;

    Consting(String val) {
        this.val = val;
    }
}

// An inum literal.
class IntConsting extends Consting {
    IntConsting(String val) {
        super(val);
    }

    String label() {
        return "inum " + val;
    }
}

// An fnum literal.
class FloatConsting extends Consting {
    FloatConsting(String val) {
        super(val);
    }

    String label() {
        return "fnum " + val;
    }
}

// The int2float node Convert inserts above an integer node that must become a float.
class Converting extends Node {
    final Node child;

    Converting(Node child) {
        this.child = child;
        this.type = SymbolTable.Type.FLOAT;
    }

    String label() {
        return "int2float";
    }

    Node[] children() {
        return new Node[] { child };
    }
}
