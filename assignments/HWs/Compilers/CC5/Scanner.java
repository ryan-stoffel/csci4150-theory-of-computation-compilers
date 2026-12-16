public class Scanner {
    // pseudocode for Scanner function
    // function Scanner() returns Token {
    //     while(s.peek() = blank) {
    //         s.advance()
    //     }
    //     if s.EOF(){
    //         any.type <- $
    //     } else {
    //         if (s.peek() is an element of {0, 1, ..., 9}) {
    //             ans <- ScanDigits()
    //         } else {
    //             ch <- s.advance()
    //             switch(ch) {
    //                 case({a, b, ..., z} - {i, f, p}) {
    //                     ans.type <- id
    //                     ans.val <- ch
    //                 }
    //                 case(f) {
    //                     ans.type <- floatdcl
    //                 }
    //                 case(i) {
    //                     ans.type <- intdcl
    //                 }
    //                 case(p) {
    //                     ans.type <- print
    //                 }
    //                 case(=) {
    //                     ans.type <- assign
    //                 }
    //                 case(+) {
    //                     ans.type <- plus
    //                 }
    //                 case(-) {
    //                     ans.type <- minus
    //                 }
    //                 case(default) {
    //                     LexicalError()
    //                 }
    //             }
    //         }
    //     return(ans)
    //     }
    // end
    // }

    private final InputStream s;

    public Scanner(String input) {
        this.s = new InputStream(input);
    }

    // Returns the next token in the input, or a $ token once the input is exhausted.
    public Token scanner() {
        while (s.peek() == ' ' || s.peek() == '\t' || s.peek() == '\n' || s.peek() == '\r') {
            s.advance();
        }

        if (s.EOF()) {
            return new Token(Token.TYPE.EOF, "$");
        }

        if (isDigit(s.peek())) {
            return scanDigits();
        }

        char ch = (char) s.advance();
        switch (ch) {
            case 'f':
                return new Token(Token.TYPE.FLOATDCL, "f");
            case 'i':
                return new Token(Token.TYPE.INTDCL, "i");
            case 'p':
                return new Token(Token.TYPE.PRINT, "p");
            case '=':
                return new Token(Token.TYPE.ASSIGN, "=");
            case '+':
                return new Token(Token.TYPE.PLUS, "+");
            case '-':
                return new Token(Token.TYPE.MINUS, "-");
            default:
                if (ch >= 'a' && ch <= 'z') {
                    return new Token(Token.TYPE.IDENTIFIER, String.valueOf(ch));
                }
                return lexicalError(ch);
        }
    }

    // pseudocode for ScanDigits function
    // function ScanDigits() returns token {
    //     tok.val <- " "
    //     while(s.peek() is an element of {0, 1, ..., 9}) {
    //         tok.val <- tok.val + s.advance()
    //     }
    //     if(s.peek() != ".") {
    //         tok.type <- inum
    //     } else {
    //         tok.type <- fnum
    //         tok.val <- tok.val + s.advance()
    //         while(s.peek() is an element of {0, 1, ..., 9}) {
    //             tok.val <- tok.val + s.advance()
    //         }
    //     }
    //     return(tok)
    //     end
    // }

    // Scans an integer literal, or a float literal when a '.' follows the leading digits.
    private Token scanDigits() {
        StringBuilder val = new StringBuilder();
        while (isDigit(s.peek())) {
            val.append((char) s.advance());
        }

        if (s.peek() != '.') {
            return new Token(Token.TYPE.INUM, val.toString());
        }

        val.append((char) s.advance());
        while (isDigit(s.peek())) {
            val.append((char) s.advance());
        }
        return new Token(Token.TYPE.FNUM, val.toString());
    }

    private static boolean isDigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    private static Token lexicalError(char ch) {
        throw new RuntimeException("LexicalError: unexpected character '" + ch + "'");
    }

    private static class InputStream {
        private final String input;
        private int pos;

        InputStream(String input) {
            this.input = input;
        }

        int peek() {
            return pos < input.length() ? input.charAt(pos) : -1;
        }

        int advance() {
            int ch = peek();
            if (ch != -1) pos++;
            return ch;
        }

        boolean EOF() {
            return peek() == -1;
        }
    }
}
