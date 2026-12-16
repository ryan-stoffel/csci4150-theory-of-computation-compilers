// Recursive-descent parser for ac statements (Figures 2.7 and 2.8).
// The token stream ts is read one token at a time from the Scanner.
public class Parser {
    private final Scanner ts;
    private Token next;

    public Parser(Scanner ts) {
        this.ts = ts;
        next = ts.scanner();
    }

    private TYPE peek() {
        return next.type;
    }

    // Consumes the next token if it is the expected type, otherwise a syntax error.
    private void match(TYPE expected) {
        if (peek() != expected) error("expected " + expected + " but found " + next.value);
        next = ts.scanner();
    }

    private void error(String message) {
        throw new RuntimeException(message);
    }

    // Stmts -> Stmt Stmts | λ
    public void stmts() {
        // marker 8: id or print predicts Stmts -> Stmt Stmts
        if (peek() == TYPE.IDENTIFIER || peek() == TYPE.PRINT) {
            System.out.println("Stmts -> Stmt Stmts");
            stmt();
            stmts();
        // marker 11: $ is the only token that can follow Stmts, so it predicts λ
        } else if (peek() == TYPE.EOF) {
            System.out.println("Stmts -> λ");
        } else {
            error("expected IDENTIFIER or PRINT but found " + next.value);
        }
    }

    // Stmt -> id assign Val Expr | print id
    private void stmt() {
        // marker 1: predict set is { id }
        if (peek() == TYPE.IDENTIFIER) {
            System.out.println("Stmt -> id assign Val Expr");
            match(TYPE.IDENTIFIER);
            match(TYPE.ASSIGN);
            val();
            expr();
        // marker 6: predict set is { print }
        } else if (peek() == TYPE.PRINT) {
            System.out.println("Stmt -> print id");
            match(TYPE.PRINT);
            match(TYPE.IDENTIFIER);
        } else {
            error("expected IDENTIFIER or PRINT but found " + next.value);
        }
    }

    // Val -> id | inum | fnum (from the Figure 2.1 grammar, needed by Stmt)
    private void val() {
        if (peek() == TYPE.IDENTIFIER || peek() == TYPE.INUM || peek() == TYPE.FNUM) {
            match(peek());
        } else {
            error("expected a value but found " + next.value);
        }
    }

    // Expr -> plus Val Expr | minus Val Expr | λ (from Figure 2.1, needed by Stmt)
    private void expr() {
        if (peek() == TYPE.PLUS || peek() == TYPE.MINUS) {
            match(peek());
            val();
            expr();
        }
    }
}
