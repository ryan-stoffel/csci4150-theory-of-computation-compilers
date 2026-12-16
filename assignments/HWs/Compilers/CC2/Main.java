// Parses one valid ac program and two programs with syntax errors.
public class Main {
    public static void main(String[] args) {
        parse("a = 5 + 3.2 p a");
        parse("b = a - 1 p 7");
        parse("= 5");
    }

    private static void parse(String program) {
        System.out.println("Input: " + program);
        try {
            new Parser(new Scanner(program)).stmts();
            System.out.println("Parse successful\n");
        } catch (RuntimeException e) {
            System.out.println("Syntax error: " + e.getMessage() + "\n");
        }
    }
}
