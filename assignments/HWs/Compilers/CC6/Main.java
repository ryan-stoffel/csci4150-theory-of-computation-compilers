import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Compiles each AC program in an input file. A line starting with "%" (e.g. "% program 1")
 * begins a new program, and every line after it up to the next "%" line is that program's source.
 * Usage: java Main [file] [n]
 *   file defaults to ACinput.text. With n, only the n-th program (1-based) is compiled.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        String file = args.length > 0 ? args[0] : "ACinput.text";
        List<String> names = new ArrayList<>();
        List<StringBuilder> programs = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of(file))) {
            if (line.trim().startsWith("%")) {
                names.add(line.trim().substring(1).trim());
                programs.add(new StringBuilder());
            } else if (!programs.isEmpty()) {
                programs.get(programs.size() - 1).append(line).append('\n');
            }
        }

        for (int i = 0; i < programs.size(); i++) {
            if (args.length > 1 && Integer.parseInt(args[1]) != i + 1) {
                continue;
            }
            String source = programs.get(i).toString();
            System.out.println("== " + names.get(i) + " ==");
            System.out.print(source);
            System.out.println("--");
            compile(source);
            System.out.println();
        }
    }

    // Runs scanner/parser, symbol table, type checker, and code generator on one program.
    // Any error stops this program only and its message is printed.
    private static void compile(String program) {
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

            System.out.println("AST:");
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
            System.out.println("dc code: " + generator.getCode());
        } catch (RuntimeException e) {
            System.out.println("Compile error -> " + e.getMessage());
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
