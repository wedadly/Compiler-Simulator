
import java.util.*;

public class Parser {

    public static boolean parse(ArrayList<Token> tokens) {

        Stack<String> stack = new Stack<>();
        Stack<TreeNode> nodeStack = new Stack<>();

        ArrayList<String> input = new ArrayList<>();

        for (Token t : tokens) {

            if (t.type.equals("Identifier")) {

                input.add("id");

            } else if (t.type.equals("Constant")) {

                input.add("num");

            } else {

                input.add(t.lexeme);
            }
        }

        input.add("$");

        stack.push("$");
        stack.push("Program");

        TreeNode root = new TreeNode("Program");

        nodeStack.push(root);

        int index = 0;
        int step = 1;

        System.out.println("\nLL(1) PARSING STEPS");
        System.out.println("--------------------------------");

        while (!stack.isEmpty()) {

            String top = stack.peek();

            String current = input.get(index);

            String stackView = stack.toString();

            String inputView = String.join(
                " ", input.subList(index, input.size())
            );

            String action;

            // ACCEPT

            if (top.equals("$") && current.equals("$")) {

                printStep(
                    step, stackView, inputView, "Accept"
                );

                System.out.println(
                    "\nSyntax Analysis: ACCEPTED"
                );

                // Parse Tree

                System.out.println("\nPARSE TREE");
                System.out.println("--------------------------------");

                root.print("");

                // Abstract Syntax Tree

                System.out.println(
                    "\nABSTRACT SYNTAX TREE (AST)"
                );

                System.out.println("--------------------------------");

                TreeNode ast = AST.build(root);

                ast.print("");

                // Semantic Analysis

                boolean semanticPassed =
                    Semantic.analyze(ast);

                if (!semanticPassed) {

                    System.out.println(
                        "\nCompilation stopped due to semantic errors."
                    );

                    return false;
                }

                // Intermediate Code Generation

                ArrayList<String> intermediateCode =
                    IntermediateCode.generate(ast);

                // Intermediate Code Optimization

                ArrayList<String> optimizedCode =
                    IntermediateOptimizer.optimize(
                        intermediateCode
                    );

                // Target Code Generation

                ArrayList<String> targetCode =
                    TargetCode.generate(optimizedCode);

                // Target Code Optimization

                TargetOptimizer.optimize(targetCode);

                System.out.println(
                    "\nCOMPILATION COMPLETED SUCCESSFULLY"
                );

                return true;
            }

            // PREDICT

            if (Grammar.rules.containsKey(top)) {

                String[] production =
                    ParsingTable.table.get(top).get(current);

                if (production == null) {

                    printStep(
                        step, stackView, inputView, "Error"
                    );

                    reportError(
                        tokens, index,
                        "Unexpected token while parsing " + top
                    );

                    return false;
                }

                stack.pop();

                TreeNode parent = nodeStack.pop();

                ArrayList<TreeNode> children =
                    new ArrayList<>();

                for (String symbol : production) {

                    TreeNode child = new TreeNode(symbol);

                    parent.addChild(child);

                    children.add(child);
                }

                for (int i = production.length - 1;
                     i >= 0; i--) {

                    if (!production[i].equals(Grammar.EPS)) {

                        stack.push(production[i]);

                        nodeStack.push(children.get(i));
                    }
                }

                action = "Predict: " + top + " -> "
                         + String.join(" ", production);
            }

            // MATCH

            else if (top.equals(current)) {

                stack.pop();

                TreeNode node = nodeStack.pop();

                if (top.equals("id") || top.equals("num")) {

                    node.addChild(
                        new TreeNode(tokens.get(index).lexeme)
                    );
                }

                index++;

                action = "Match: " + current;
            }

            // SYNTAX ERROR

            else {

                printStep(
                    step, stackView, inputView, "Error"
                );

                reportError(
                    tokens, index,
                    "Expected '" + top + "'"
                );

                return false;
            }

            printStep(
                step, stackView, inputView, action
            );

            step++;
        }

        return false;
    }

    static void printStep(int step, String stack,
                          String input, String action) {

        System.out.println("\nSTEP " + step);

        System.out.println("--------------------------------");

        System.out.println("Stack  : " + stack);

        System.out.println("Input  : " + input);

        System.out.println("Action : " + action);
    }

    static void reportError(ArrayList<Token> tokens,
                            int index, String message) {

        System.out.println("\nSYNTAX ERROR: " + message);

        if (index < tokens.size()) {

            Token t = tokens.get(index);

            System.out.println("Found: " + t.lexeme);

            System.out.println("Line: " + t.line);

            System.out.println("Column: " + t.column);

        } else {

            System.out.println("Unexpected end of input.");
        }

        System.out.println("Syntax Analysis: REJECTED");
    }
}
