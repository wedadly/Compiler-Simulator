
import java.util.*;

public class ParsingTable {

    static Map<String, Map<String, String[]>> table =
        new LinkedHashMap<>();

    public static void build() {

        Grammar.calculateFirst();
        Grammar.calculateFollow();

        table.clear();

        for (String name : Grammar.rules.keySet()) {
            table.put(name, new LinkedHashMap<>());
        }

        for (String name : Grammar.rules.keySet()) {

            for (String[] production : Grammar.rules.get(name)) {

                Set<String> values =
                    Grammar.firstOf(production);

                boolean nullable =
                    values.remove(Grammar.EPS);

                if (nullable) {
                    values.addAll(Grammar.follow.get(name));
                }

                for (String terminal : values) {

                    Map<String, String[]> row =
                        table.get(name);

                    if (row.containsKey(terminal)) {

                        throw new IllegalStateException(
                            "LL(1) Conflict: "
                            + name + ", " + terminal
                        );
                    }

                    row.put(terminal, production);
                }
            }
        }

        System.out.println("\nLL PARSING TABLE");
        System.out.println("--------------------------------");

        for (String name : table.keySet()) {

            for (String terminal : table.get(name).keySet()) {

                String[] production =
                    table.get(name).get(terminal);

                System.out.println(
                    "M[" + name + ", " + terminal + "] = "
                    + name + " -> "
                    + String.join(" ", production)
                );
            }
        }

        System.out.println("\nNo LL(1) conflicts found.");
    }
}

