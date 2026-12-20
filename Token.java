
public class Token {

    String lexeme;
    String type;
    int line;
    int column;

    public Token(String lexeme, String type,
                 int line, int column) {

        this.lexeme = lexeme;
        this.type = type;
        this.line = line;
        this.column = column;
    }
}

