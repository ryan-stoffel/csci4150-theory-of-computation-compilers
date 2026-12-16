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
        s = new InputStream(input);
    }

    // Returns the next token in the stream, or an EOF token when the input is used up.
    public Token scanner() {
        while (s.peek() == ' ') s.advance();
        if (s.peek() == -1) return new Token(TYPE.EOF, "$");
        if (isDigit(s.peek())) return scanDigits();

        char ch = (char) s.advance();
        switch (ch) {
            case 'f': return new Token(TYPE.FLOAT, "f");
            case 'i': return new Token(TYPE.INT, "i");
            case 'p': return new Token(TYPE.PRINT, "p");
            case '=': return new Token(TYPE.ASSIGN, "=");
            case '+': return new Token(TYPE.PLUS, "+");
            case '-': return new Token(TYPE.MINUS, "-");
            default:
                // every other lowercase letter is an id
                if (ch >= 'a' && ch <= 'z') return new Token(TYPE.IDENTIFIER, String.valueOf(ch));
                throw new RuntimeException("Lexical error at '" + ch + "'");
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

    private Token scanDigits() {
        String val = "";
        while (isDigit(s.peek())) val += (char) s.advance();
        if (s.peek() != '.') return new Token(TYPE.INUM, val);

        val += (char) s.advance();
        while (isDigit(s.peek())) val += (char) s.advance();
        return new Token(TYPE.FNUM, val);
    }

    private static boolean isDigit(int c) {
        return c >= '0' && c <= '9';
    }

    // Character stream with one character of lookahead. peek and advance return -1 at the end.
    private static class InputStream {
        private final String input;
        private int pos = 0;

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
    }
}
