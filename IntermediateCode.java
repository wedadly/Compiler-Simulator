
import java.util.ArrayList;

public class IntermediateCode {

    static int tempCount;
    static int labelCount;

    static ArrayList<String> instructions =
        new ArrayList<>();

    public static ArrayList<String> generate(TreeNode root) {

        tempCount = 0;
        labelCount = 0;

        instructions.clear();

        visit(root);

        System.out.println("\nINTERMEDIATE CODE");
        System.out.println("--------------------------------");

        for (String instruction : instructions) {

            System.out.println(instruction);
        }

        return new ArrayList<>(instructions);
    }

    static String newTemp() {

        return "t" + (++tempCount);
    }

    static String newLabel() {

        return "L" + (++labelCount);
    }

    static void emit(String instruction) {

        instructions.add(instruction);
    }

    static void visit(TreeNode node) {

        switch (node.value) {

            case "Program":
            case "Body":

                for (TreeNode child : node.children) {

                    visit(child);
                }

                break;

            case "Declaration":

                String name = node.children.get(1).value;

                if (node.children.size() > 2) {

                    String result =
                        expression(node.children.get(2));

                    emit(name + " = " + result);
                }

                break;

            case "=":

                String variable =
                    node.children.get(0).value;

                String result =
                    expression(node.children.get(1));

                emit(variable + " = " + result);

                break;

            case "for":

                String start = newLabel();
                String end = newLabel();

                // Initialization

                visit(node.children.get(0));

                emit(start + ":");

                // Condition

                TreeNode condition = node.children.get(1);

                String left =
                    expression(condition.children.get(0));

                String right =
                    expression(condition.children.get(1));

                emit("ifFalse " + left + " "
                    + condition.value + " " + right
                    + " goto " + end);

                // Loop body

                visit(node.children.get(3));

                // Update

                visit(node.children.get(2));

                emit("goto " + start);

                emit(end + ":");

                break;

            case "++":

                String inc = node.children.get(0).value;

                emit(inc + " = " + inc + " + 1");

                break;

            case "--":

                String dec = node.children.get(0).value;

                emit(dec + " = " + dec + " - 1");

                break;
        }
    }

    static String expression(TreeNode node) {

        if (node.children.isEmpty()) {

            return node.value;
        }

        String left =
            expression(node.children.get(0));

        String right =
            expression(node.children.get(1));

        String temp = newTemp();

        emit(temp + " = " + left + " "
            + node.value + " " + right);

        return temp;
    }
}

