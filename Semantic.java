
import java.util.*;

public class Semantic {

    static Stack<Map<String, String>> scopes =
        new Stack<>();

    static int errors;

    public static boolean analyze(TreeNode root) {

        scopes.clear();
        errors = 0;

        scopes.push(new LinkedHashMap<>());

        System.out.println("\nSEMANTIC ANALYSIS");
        System.out.println("--------------------------------");

        visit(root);

        scopes.pop();

        System.out.println("\nSEMANTIC ERROR REPORT");
        System.out.println("--------------------------------");

        System.out.println("Total semantic errors: " + errors);

        if (errors == 0) {

            System.out.println("Semantic Analysis: PASSED");
            return true;

        } else {

            System.out.println("Semantic Analysis: FAILED");
            return false;
        }
    }

    static void visit(TreeNode node) {

        switch (node.value) {

            case "Program":

                for (TreeNode child : node.children) {
                    visit(child);
                }

                break;

            case "Declaration":

                String type = node.children.get(0).value;
                String name = node.children.get(1).value;

                if (scopes.peek().containsKey(name)) {

                    error("Redeclaration of variable: " + name);

                } else {

                    scopes.peek().put(name, type);

                    System.out.println(
                        "Declared: " + name + " (" + type + ")"
                    );
                }

                if (node.children.size() > 2) {

                    String actual =
                        expressionType(node.children.get(2));

                    checkType(type, actual, name);
                }

                break;

            case "=":

                String variable = node.children.get(0).value;

                String expected = lookup(variable);

                String actual =
                    expressionType(node.children.get(1));

                checkType(expected, actual, variable);

                break;

            case "for":

                scopes.push(new LinkedHashMap<>());

                System.out.println("Entering for-loop scope");

                visit(node.children.get(0));

                expressionType(node.children.get(1));

                visit(node.children.get(2));

                visit(node.children.get(3));

                scopes.pop();

                System.out.println("Leaving for-loop scope");

                break;

            case "Body":

                scopes.push(new LinkedHashMap<>());

                for (TreeNode child : node.children) {
                    visit(child);
                }

                scopes.pop();

                break;

            case "++":
            case "--":

                lookup(node.children.get(0).value);

                break;
        }
    }

    static String expressionType(TreeNode node) {

        if (node.children.isEmpty()) {

            if (node.value.matches("[0-9]+")) {
                return "int";
            }

            if (node.value.matches("[0-9]+\\.[0-9]+")) {
                return "float";
            }

            return lookup(node.value);
        }

        String left = expressionType(node.children.get(0));

        String right = expressionType(node.children.get(1));

        if (left.equals("error") || right.equals("error")) {
            return "error";
        }

        if (node.value.equals("%") &&
            (left.equals("float") || right.equals("float"))) {

            error("Modulus requires integer operands");

            return "error";
        }

        if (node.value.matches("<|>|<=|>=|==|!=")) {
            return "int";
        }

        if (left.equals("float") || right.equals("float")) {
            return "float";
        }

        return "int";
    }

    static String lookup(String name) {

        for (int i = scopes.size() - 1; i >= 0; i--) {

            if (scopes.get(i).containsKey(name)) {

                return scopes.get(i).get(name);
            }
        }

        error("Undeclared variable: " + name);

        return "error";
    }

    static void checkType(String expected,
                          String actual, String name) {

        if (expected.equals("error") ||
            actual.equals("error")) {

            return;
        }

        if (expected.equals("int") &&
            actual.equals("float")) {

            error("Type mismatch: float assigned to int variable "
                  + name);
        }
    }

    static void error(String message) {

        errors++;

        System.out.println("ERROR: " + message);
    }
}

