
import java.util.*;

public class TargetOptimizer {

    public static ArrayList<String> optimize(
            ArrayList<String> code) {

        ArrayList<String> optimized =
            new ArrayList<>(code);

        // Peephole Optimization

        for (int i = 0; i < optimized.size() - 1; i++) {

            String current = optimized.get(i);
            String next = optimized.get(i + 1);

            // Remove redundant register reload

            if (current.matches("MOV \\w+, R1")
                && !current.equals("MOV R1, R1")) {

                String variable =
                    current.substring(4).split(",")[0];

                if (next.equals("MOV R1, " + variable)) {

                    optimized.remove(i + 1);
                    i--;
                }
            }
        }

        // Combine immediate assignments

        for (int i = 0; i < optimized.size() - 2; i++) {

            String current = optimized.get(i);
            String next = optimized.get(i + 1);
            String third = optimized.get(i + 2);

            if (current.matches("MOV R1, -?\\d+")
                && next.matches("MOV \\w+, R1")
                && !next.equals("MOV R1, R1")
                && third.startsWith("MOV R1, ")
                && !third.equals("MOV R1, R1")) {

                String value = current.substring(8);

                String variable =
                    next.substring(4).split(",")[0];

                optimized.set(
                    i, "MOV " + variable + ", " + value
                );

                optimized.remove(i + 1);

                i--;
            }
        }

        // Remove self-move instructions

        optimized.removeIf(instruction -> {

            if (!instruction.startsWith("MOV ")) {
                return false;
            }

            String[] parts =
                instruction.substring(4).split(", ");

            return parts.length == 2
                && parts[0].equals(parts[1]);
        });

        System.out.println("\nOPTIMIZED TARGET CODE");
        System.out.println("--------------------------------");

        for (String instruction : optimized) {

            System.out.println(instruction);
        }

        int before = countInstructions(code);
        int after = countInstructions(optimized);

        double reduction = before == 0 ? 0 :
            (before - after) * 100.0 / before;

        System.out.println("\nTARGET OPTIMIZATION REPORT");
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
