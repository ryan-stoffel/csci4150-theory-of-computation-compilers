import java.util.ArrayList;
import java.util.List;

/**
 * Recursive-descent parser for the AC language.
 * One token of lookahead is held in `lookahead`; next_token() inspects it and
 * match() consumes it, pulling the next token from the Scanner.
 * Prog() returns the SymDeclaring node for each declaration and the AST for each statement.
 */
public class Parser {
    /** The parsed program: its declarations and its statement ASTs, in source order. */
    public record Program(List<SymDeclaring> declarations, List<Node> statements) { }

    private final Scanner scanner;
    private Token lookahead;
    private final List<SymDeclaring> declarations = new ArrayList<>();
    private final List<Node> statements = new ArrayList<>();

    public Parser(String input) {
        this.scanner = new Scanner(input);
        this.lookahead = scanner.scanner();
    }

    // pseudocode for next_token function
    // function next_token() returns token type {
    //     return(type of the next unconsumed token in the input)
    // }

    /** Returns the type of the next unconsumed token without consuming it. */
    private Token.TYPE next_token() {
        return lookahead.type;
    }

    // pseudocode for match procedure
    // procedure match(ts) {
    //     if (ts != next_token()) {
    //         SyntaxError()
    //     } else {
    //         advance to the next token
    //     }
    // }

    /** Consumes the lookahead token if it has type ts, otherwise reports a syntax error. */
    private Token match(Token.TYPE ts) {
        if (ts != next_token()) {
            SyntaxError(ts);
        }
        Token matched = lookahead;
        lookahead = scanner.scanner();
        return matched;
    }

    // pseudocode for Prog procedure
    // procedure Prog() {
    //     switch(next_token()) {
    //         case(floatdcl, intdcl, id, print, $) {
    //             Dcls()
    //             Stmts()
    //             match($)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Prog -> Dcls Stmts $ */
    public Program Prog() {
        switch (next_token()) {
            case FLOATDCL:
            case INTDCL:
            case IDENTIFIER:
            case PRINT:
            case EOF:
                Dcls();
                Stmts();
                match(Token.TYPE.EOF);
                break;
            default:
                SyntaxError();
                break;
        }
        return new Program(declarations, statements);
    }

    // pseudocode for Dcls procedure
    // procedure Dcls() {
    //     switch(next_token()) {
    //         case(floatdcl, intdcl) {
    //             Dcl()
    //             Dcls()
    //         }
    //         case(id, print, $) {
    //             // lambda (empty production)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Dcls -> Dcl Dcls | lambda */
    private void Dcls() {
        switch (next_token()) {
            case FLOATDCL:
            case INTDCL:
                Dcl();
                Dcls();
                break;
            case IDENTIFIER:
            case PRINT:
            case EOF:
                // lambda: no declarations left
                break;
            default:
                SyntaxError();
                break;
        }
    }

    // pseudocode for Dcl procedure
    // procedure Dcl() {
    //     switch(next_token()) {
    //         case(floatdcl) {
    //             match(floatdcl)
    //             match(id)
    //         }
    //         case(intdcl) {
    //             match(intdcl)
    //             match(id)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Dcl -> floatdcl id | intdcl id */
    private void Dcl() {
        switch (next_token()) {
            case FLOATDCL:
                match(Token.TYPE.FLOATDCL);
                declarations.add(new SymDeclaring(Token.TYPE.FLOATDCL, match(Token.TYPE.IDENTIFIER).value));
                break;
            case INTDCL:
                match(Token.TYPE.INTDCL);
                declarations.add(new SymDeclaring(Token.TYPE.INTDCL, match(Token.TYPE.IDENTIFIER).value));
                break;
            default:
                SyntaxError();
                break;
        }
    }

    // pseudocode for Stmts procedure
    // procedure Stmts() {
    //     switch(next_token()) {
    //         case(id, print) {
    //             Stmt()
    //             Stmts()
    //         }
    //         case($) {
    //             // lambda (empty production)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Stmts -> Stmt Stmts | lambda */
    private void Stmts() {
        switch (next_token()) {
            case IDENTIFIER:
            case PRINT:
                statements.add(Stmt());
                Stmts();
                break;
            case EOF:
                // lambda: no statements left
                break;
            default:
                SyntaxError();
                break;
        }
    }

    // pseudocode for Stmt procedure
    // procedure Stmt() {
    //     switch(next_token()) {
    //         case(id) {
    //             match(id)
    //             match(assign)
    //             Val()
    //             Expr()
    //         }
    //         case(print) {
    //             match(print)
    //             match(id)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Stmt -> id assign Val Expr | print id. Returns the statement's AST. */
    private Node Stmt() {
        switch (next_token()) {
            case IDENTIFIER:
                SymReferencing target = new SymReferencing(match(Token.TYPE.IDENTIFIER).value);
                match(Token.TYPE.ASSIGN);
                return new Assigning(target, Expr(Val()));
            case PRINT:
                match(Token.TYPE.PRINT);
                return new Printing(new SymReferencing(match(Token.TYPE.IDENTIFIER).value));
            default:
                SyntaxError();
                return null;
        }
    }

    // pseudocode for Expr procedure
    // procedure Expr() {
    //     switch(next_token()) {
    //         case(plus) {
    //             match(plus)
    //             Val()
    //             Expr()
    //         }
    //         case(minus) {
    //             match(minus)
    //             Val()
    //             Expr()
    //         }
    //         case(id, print, $) {
    //             // lambda (empty production)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /**
     * Expr -> plus Val Expr | minus Val Expr | lambda
     * left is the expression parsed so far. Operators group left to right.
     */
    private Node Expr(Node left) {
        switch (next_token()) {
            case PLUS:
                match(Token.TYPE.PLUS);
                return Expr(new Computing("plus", left, Val()));
            case MINUS:
                match(Token.TYPE.MINUS);
                return Expr(new Computing("minus", left, Val()));
            case IDENTIFIER:
            case PRINT:
            case EOF:
                // lambda: expression is finished
                return left;
            default:
                SyntaxError();
                return null;
        }
    }

    // pseudocode for Val procedure
    // procedure Val() {
    //     switch(next_token()) {
    //         case(id) {
    //             match(id)
    //         }
    //         case(inum) {
    //             match(inum)
    //         }
    //         case(fnum) {
    //             match(fnum)
    //         }
    //         case(default) {
    //             SyntaxError()
    //         }
    //     }
    // end
    // }

    /** Val -> id | inum | fnum. Returns the leaf node for the value. */
    private Node Val() {
        switch (next_token()) {
            case IDENTIFIER:
                return new SymReferencing(match(Token.TYPE.IDENTIFIER).value);
            case INUM:
                return new IntConsting(match(Token.TYPE.INUM).value);
            case FNUM:
                return new FloatConsting(match(Token.TYPE.FNUM).value);
            default:
                SyntaxError();
                return null;
        }
    }

    private void SyntaxError() {
        throw new RuntimeException(
            "SyntaxError: unexpected token '" + lookahead.value + "' (" + lookahead.type + ")");
    }

    private void SyntaxError(Token.TYPE expected) {
        throw new RuntimeException(
            "SyntaxError: expected " + expected + " but found '" + lookahead.value
            + "' (" + lookahead.type + ")");
    }
}
