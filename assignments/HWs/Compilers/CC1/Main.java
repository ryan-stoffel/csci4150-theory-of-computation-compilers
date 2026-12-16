// Scans the example ac program from the textbook and prints every token.
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner("f b i a a = 5 b = a + 3.2 p b");
        Token tok;
        do {
            tok = scanner.scanner();
            tok.print();
        } while (tok.type != TYPE.EOF);
    }
}
