
import java.util.ArrayList;

public class TargetCode {

    public static ArrayList<String> generate(
            ArrayList<String> intermediateCode) {

        ArrayList<String> target = new ArrayList<>();

        for (String instruction : intermediateCode) {

            // Labels

            if (instruction.endsWith(":")) {

                target.add(instruction);
            }

            // Conditional Jump

            else if (instruction.startsWith("ifFalse ")) {

                String[] parts = instruction.split(" ");

                String left = parts[1];
                String operator = parts[2];
                String right = parts[3];
                String label = parts[5];

                target.add("MOV R1, " + left);
                target.add("CMP R1, " + right);

                String jump = reverseJump(operator);

                target.add(jump + " " + label);
            }

            // Unconditional Jump

            else if (instruction.startsWith("goto ")) {

                target.add(
                    "JMP " + instruction.substring(5)
                );
            }

            // Assignment and Arithmetic

            else if (instruction.contains(" = ")) {

                String[] parts =
                    instruction.split(" = ", 2);

                String destination = parts[0];

                String[] expression =
                    parts[1].split(" ");

                // Simple Assignment

                if (expression.length == 1) {

                    target.add("MOV R1, " + expression[0]);

                    target.add("MOV " + destination + ", R1");
                }

                // Arithmetic Expression

                else if (expression.length == 3) {

                    String left = expression[0];
                    String operator = expression[1];
                    String right = expression[2];

                    target.add("MOV R1, " + left);

                    target.add(
                        operation(operator) + " R1, " + right
                    );

                    target.add("MOV " + destination + ", R1");
                }
            }
        }

        System.out.println("\nTARGET CODE");
        System.out.println("--------------------------------");

        for (String instruction : target) {

            System.out.println(instruction);
        }

        return target;
    }

    static String operation(String operator) {

        switch (operator) {

            case "+":
                return "ADD";

            case "-":
                return "SUB";

            case "*":
                return "MUL";

            case "/":
                return "DIV";

            case "%":
                return "MOD";

            default:
                throw new IllegalArgumentException(
                    "Unsupported operator: " + operator
                );
        }
    }

    static String reverseJump(String operator) {

        switch (operator) {

            case "<":
                return "JGE";

            case "<=":
                return "JG";

            case ">":
                return "JLE";

            case ">=":
                return "JL";

            case "==":
                return "JNE";

            case "!=":
                return "JE";

            default:
                throw new IllegalArgumentException(
                    "Unsupported condition: " + operator
                );
        }
    }
}

