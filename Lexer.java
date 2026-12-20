
import java.util.regex.*;
import java.util.*;

public class Lexer {

    public static ArrayList<Token> analyze(String code) {

        ArrayList<Token> tokens = new ArrayList<>();

        Map<String, String> symbolTable = new LinkedHashMap<>();

        String currentType = "";
        int errorCount = 0;

        String regex =
              "\\b(int|float|for)\\b"
            + "|[a-zA-Z_][a-zA-Z0-9_]*"
            + "|[0-9][a-zA-Z0-9_.]*"
            + "|<=|>=|==|!=|\\+\\+|--"
            + "|[+*/%=<>-]"
            + "|[;(){},]"
            + "|\\S";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(code);

        System.out.println("LEXICAL ANALYSIS");
        System.out.println("--------------------------------");

        while (matcher.find()) {

            String token = matcher.group();
            String type;

            int position = matcher.start();
            int line = 1;
            int column = 1;

            for (int j = 0; j < position; j++) {

                if (code.charAt(j) == '\n') {
                    line++;
                    column = 1;
                } else {
                    column++;
                }
            }

            // Token Classification

            if (token.matches("int|float|for")) {

                type = "Keyword";

            } else if (token.matches(
                    "[a-zA-Z_][a-zA-Z0-9_]*")) {

                type = "Identifier";

            } else if (token.matches(
                    "[0-9]+(\\.[0-9]+)?")) {

                type = "Constant";

            } else if (token.matches(
                    "<=|>=|==|!=|\\+\\+|--|[+*/%=<>-]")) {

                type = "Operator";

            } else if (token.matches("[;(){},]")) {

                type = "Punctuation";

            } else {

                type = "Lexical Error";
                errorCount++;

                if (Character.isDigit(token.charAt(0))) {

                    System.out.println(
                        "ERROR: Malformed constant '" + token
                        + "' at Line " + line
                        + ", Column " + column
                    );

                } else {

                    System.out.println(
                        "ERROR: Invalid token '" + token
                        + "' at Line " + line
                        + ", Column " + column
                    );
                }
            }

            // Symbol Table

            if (token.equals("int") || token.equals("float")) {

                currentType = token;

            } else if (type.equals("Identifier")
                       && !currentType.isEmpty()) {

                symbolTable.putIfAbsent(
                    token,
                    currentType + " | Line: " + line
                );

                currentType = "";

            } else {

                currentType = "";
            }

            // Store Token

            tokens.add(
                new Token(token, type, line, column)
            );

            // Display Token

            System.out.printf(
                "%-10s %-15s Line: %d Column: %d%n",
                token, type, line, column
            );
        }

        // Display Symbol Table

        System.out.println("\nSYMBOL TABLE");
        System.out.println("--------------------------------");

        for (String name : symbolTable.keySet()) {

            System.out.println(
                name + " | " + symbolTable.get(name)
            );
        }

        // Lexical Error Report

        System.out.println("\nLEXICAL ERROR REPORT");
        System.out.println("--------------------------------");

        if (errorCount == 0) {

            System.out.println("No lexical errors found.");

        } else {

            System.out.println(
                "Total lexical errors: " + errorCount
            );
        }

        return tokens;
    }
}
