import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Sample AC program from the textbook; a command-line argument overrides it.
        String program = args.length > 0 ? args[0] : "f b i a a = 5 b = a + 3.2 p b";

        System.out.println("Input: " + program);

        try {
            List<SymDeclaring> declarations = new Parser(program).Prog();
            System.out.println("Parse successful.");

            SymbolTable symbols = new SymbolTable();
            for (SymDeclaring n : declarations) {
                symbols.visit(n);
            }

            System.out.println();
            symbols.print();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}
