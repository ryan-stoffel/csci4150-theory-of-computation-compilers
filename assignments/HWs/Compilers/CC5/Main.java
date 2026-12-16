public class Main {
    public static void main(String[] args) {
        // Sample AC program from the textbook; a command-line argument overrides it.
        String program = args.length > 0 ? args[0] : "f b i a a = 5 b = a + 3.2 p b";

        System.out.println("Input: " + program);

        try {
            Parser.Program ast = new Parser(program).Prog();
            System.out.println("Parse successful.");

            SymbolTable symbols = new SymbolTable();
            for (SymDeclaring n : ast.declarations()) {
                symbols.visit(n);
            }

            TypeChecker checker = new TypeChecker(symbols);
            for (Node n : ast.statements()) {
                checker.check(n);
            }
            System.out.println("Type check successful.");

            System.out.println();
            System.out.println("Program");
            for (SymDeclaring n : ast.declarations()) {
                System.out.println("  " + n.getType().toString().toLowerCase() + " " + n.getId());
            }
            for (Node n : ast.statements()) {
                printTree(n, "  ");
            }

            CodeGenerator generator = new CodeGenerator();
            for (Node n : ast.statements()) {
                generator.CodeGen(n);
            }
            System.out.println();
            System.out.println("dc code:");
            System.out.println(generator.getCode());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    // Prints n and its children, one node per line, with each node's type (Figure 2.13).
    private static void printTree(Node n, String indent) {
        String type = n.type == null ? "" : " : " + n.type.toString().toLowerCase();
        System.out.println(indent + n.label() + type);
        for (Node child : n.children()) {
            printTree(child, indent + "  ");
        }
    }
}
