public class Token {
    public static enum TYPE {
        IDENTIFIER,
        FLOATDCL,
        INTDCL,
        PRINT,
        ASSIGN,
        PLUS,
        MINUS,
        INUM,
        FNUM,
        EOF
    }

    public TYPE type;
    public String value;

    public Token(TYPE type, String value) {
        this.type = type;
        this.value = value;
    }

    public void print() {
        System.out.println("Value: " + this.value);
        switch (this.type) {
            case IDENTIFIER:
                System.out.println("Type: Identifier");
                break;
            case FLOATDCL:
                System.out.println("Type: Float declaration");
                break;
            case INTDCL:
                System.out.println("Type: Int declaration");
                break;
            case PRINT:
                System.out.println("Type: Print");
                break;
            case ASSIGN:
                System.out.println("Type: Assign");
                break;
            case PLUS:
                System.out.println("Type: Plus");
                break;
            case MINUS:
                System.out.println("Type: Minus");
                break;
            case INUM:
                System.out.println("Type: Integer number");
                break;
            case FNUM:
                System.out.println("Type: Float number");
                break;
            case EOF:
                System.out.println("Type: $ (end of input)");
                break;
            default:
                System.out.println("ERROR");
                break;
        }
    }
}
