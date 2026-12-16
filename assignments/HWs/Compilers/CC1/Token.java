// Token types for the ac language. EOF is the $ end marker.
enum TYPE {
    IDENTIFIER,
    FLOAT,
    INT,
    PRINT,
    ASSIGN,
    PLUS,
    MINUS,
    INUM,
    FNUM,
    EOF
}

// A token produced by the Scanner. value holds the text that was scanned.
public class Token {
    public TYPE type;
    public String value;

    public Token(TYPE type, String value) {
        this.type = type;
        this.value = value;
    }

    public void print() {
        String name;
        switch (this.type) {
            case IDENTIFIER: name = "Identifier"; break;
            case FLOAT: name = "Float"; break;
            case INT: name = "Int"; break;
            case PRINT: name = "Print"; break;
            case ASSIGN: name = "Assign"; break;
            case PLUS: name = "Plus"; break;
            case MINUS: name = "Minus"; break;
            case INUM: name = "Inum"; break;
            case FNUM: name = "Fnum"; break;
            default: name = "EOF"; break;
        }
        System.out.println("Type: " + name + ", Value: " + this.value);
    }
}
