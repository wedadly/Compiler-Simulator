
import java.util.*;

public class IntermediateOptimizer {

    public static ArrayList<String> optimize(
            ArrayList<String> code) {

        ArrayList<String> optimized = new ArrayList<>();

        // Constant Folding and Algebraic Simplification

        for (String instruction : code) {

            optimized.add(simplify(instruction));
        }

        // Redundant Temporary Elimination

        for (int i = 0; i < optimized.size() - 1; i++) {

            String current = optimized.get(i);
            String next = optimized.get(i + 1);

            String[] first = current.split(" = ", 2);
            String[] second = next.split(" = ", 2);

            if (first.length == 2 && second.length == 2) {

                String temp = first[0];

                if (temp.matches("t[0-9]+")
                    && second[1].equals(temp)
                    && !second[0].equals(temp)
                    && countOccurrences(optimized, temp) == 2) {

                    optimized.set(
                        i, second[0] + " = " + first[1]
                    );

                    optimized.remove(i + 1);

                    i--;
                }
            }
        }

        System.out.println(
            "\nOPTIMIZED INTERMEDIATE CODE"
        );

        System.out.println("--------------------------------");

        for (String instruction : optimized) {

            System.out.println(instruction);
        }

        int before = countInstructions(code);
        int after = countInstructions(optimized);

        double reduction = before == 0 ? 0 :
            (before - after) * 100.0 / before;

        System.out.println("\nOPTIMIZATION REPORT");
        System.out.println("--------------------------------");

        System.out.println(
            "Before Optimization: " + before
        );

        System.out.println(
            "After Optimization: " + after
        );

        System.out.println(
            "Instructions Removed: " + (before - after)
        );

        System.out.printf(
            "Reduction: %.2f%%%n", reduction
        );

        return optimized;
    }

    static String simplify(String instruction) {

        String[] parts = instruction.split(" = ", 2);

        if (parts.length != 2) {
            return instruction;
        }

        String destination = parts[0];

        String[] expression = parts[1].split(" ");

        if (expression.length != 3) {
            return instruction;
        }

        String left = expression[0];
        String operator = expression[1];
        String right = expression[2];

        // Constant Folding

        if (left.matches("[0-9]+")
            && right.matches("[0-9]+")) {

            try {

                int a = Integer.parseInt(left);
                int b = Integer.parseInt(right);
                int result;

                switch (operator) {

                    case "+":
                        result = Math.addExact(a, b);
                        break;

                    case "-":
                        result = Math.subtractExact(a, b);
                        break;

                    case "*":
                        result = Math.multiplyExact(a, b);
                        break;

                    case "/":

                        if (b == 0) {
                            return instruction;
                        }

                        result = a / b;
                        break;

                    case "%":

                        if (b == 0) {
                            return instruction;
                        }

                        result = a % b;
                        break;

                    default:
                        return instruction;
                }

                return destination + " = " + result;

            } catch (ArithmeticException |
                     NumberFormatException e) {

                return instruction;
            }
        }

        // Algebraic Simplification

        if (operator.equals("+") && right.equals("0")) {
            return destination + " = " + left;
        }

        if (operator.equals("+") && left.equals("0")) {
            return destination + " = " + right;
        }

        if (operator.equals("-") && right.equals("0")) {
            return destination + " = " + left;
        }

        if (operator.equals("*") && right.equals("1")) {
            return destination + " = " + left;
        }

        if (operator.equals("*") && left.equals("1")) {
            return destination + " = " + right;
        }

        if (operator.equals("/") && right.equals("1")) {
            return destination + " = " + left;
        }

        return instruction;
    }

    static int countOccurrences(
            ArrayList<String> code, String variable) {

        int count = 0;

        for (String instruction : code) {

            String[] words =
                instruction.split("[^a-zA-Z0-9_]+");

            for (String word : words) {

                if (word.equals(variable)) {
                    count++;
                }
            }
        }

        return count;
    }

    static int countInstructions(ArrayList<String> code) {

        int count = 0;

        for (String instruction : code) {

            if (!instruction.endsWith(":")) {
                count++;
            }
        }

        return count;
    }
}
