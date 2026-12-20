
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        String code = "int sum = 0;\n"
                    + "for (int i = 1; i <= 5; i++) {\n"
                    + "    sum = sum + i * 2;\n"
                    + "}";

        ArrayList<Token> tokens = Lexer.analyze(code);

        System.out.println("\nTOKEN STREAM");
        System.out.println("--------------------------------");

        for (Token t : tokens) {

            System.out.print(t.lexeme + " ");
        }

        System.out.println();

        System.out.println(
            "Total Tokens: " + tokens.size()
        );

        for (Token t : tokens) {

            if (t.type.equals("Lexical Error")) {

                System.out.println(
                    "Compilation stopped due to lexical errors."
                );

                return;
            }
        }

        Grammar.display();

        ParsingTable.build();

        Parser.parse(tokens);
    }
}
