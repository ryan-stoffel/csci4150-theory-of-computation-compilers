// AST node for one declaration. type is FLOATDCL or INTDCL, id is the declared identifier.
public class SymDeclaring {
    private final Token.TYPE type;
    private final String id;

    public SymDeclaring(Token.TYPE type, String id) {
        this.type = type;
        this.id = id;
    }

    public Token.TYPE getType() {
        return type;
    }

    public String getId() {
        return id;
    }
}
