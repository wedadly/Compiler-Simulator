
import java.util.*;

public class Grammar {

    static final String EPS = "epsilon";

    static Map<String, List<String[]>> rules =
        new LinkedHashMap<>();

    static Map<String, Set<String>> first =
        new LinkedHashMap<>();

    static Map<String, Set<String>> follow =
        new LinkedHashMap<>();

    static {

        add("Program", "StmtList");

        add("StmtList", "Stmt StmtList", EPS);

        add("Stmt", "Decl ;", "Assign ;", "Loop");

        add("Decl", "Type id Init");

        add("Type", "int", "float");

        add("Init", "= Expr", EPS);

        add("Assign", "id = Expr");

        add("Loop",
            "for ( Decl ; Cond ; Update ) { StmtList }");

        add("Cond", "Expr RelOp Expr");

        add("RelOp", "<", ">", "<=", ">=", "==", "!=");

        add("Update", "id UpdateOp");

        add("UpdateOp", "++", "--");

        add("Expr", "Term ExprPrime");

        add("ExprPrime",
            "+ Term ExprPrime",
            "- Term ExprPrime", EPS);

        add("Term", "Factor TermPrime");

        add("TermPrime",
            "* Factor TermPrime",
            "/ Factor TermPrime",
            "% Factor TermPrime", EPS);

        add("Factor", "id", "num", "( Expr )");
    }

    static void add(String name, String... productions) {

        List<String[]> list = new ArrayList<>();

        for (String production : productions) {
            list.add(production.split(" "));
        }

        rules.put(name, list);
    }

    // FIRST of a sequence

    static Set<String> firstOf(String[] sequence) {

        Set<String> result = new LinkedHashSet<>();

        boolean nullable = true;

        for (String symbol : sequence) {

            Set<String> current;

            if (rules.containsKey(symbol)) {
                current = first.get(symbol);
            } else {
                current = Collections.singleton(symbol);
            }

            for (String value : current) {
                if (!value.equals(EPS)) {
                    result.add(value);
                }
            }

            if (!current.contains(EPS)) {
                nullable = false;
                break;
            }
        }

        if (nullable) {
            result.add(EPS);
        }

        return result;
    }

    // Calculate FIRST sets

    static void calculateFirst() {

        for (String name : rules.keySet()) {
            first.put(name, new LinkedHashSet<>());
        }

        boolean changed;

        do {

            changed = false;

            for (String name : rules.keySet()) {

                for (String[] production : rules.get(name)) {

                    if (first.get(name).addAll(
                            firstOf(production))) {

                        changed = true;
                    }
                }
            }

        } while (changed);
    }

    // Calculate FOLLOW sets

    static void calculateFollow() {

        for (String name : rules.keySet()) {
            follow.put(name, new LinkedHashSet<>());
        }

        follow.get("Program").add("$");

        boolean changed;

        do {

            changed = false;

            for (String name : rules.keySet()) {

                for (String[] production : rules.get(name)) {

                    for (int i = 0; i < production.length; i++) {

                        String symbol = production[i];

                        if (!rules.containsKey(symbol)) {
                            continue;
                        }

                        String[] remaining =
                            Arrays.copyOfRange(
                                production,
                                i + 1,
                                production.length
                            );

                        Set<String> values =
                            firstOf(remaining);

                        boolean nullable = values.remove(EPS);

                        if (follow.get(symbol).addAll(values)) {
                            changed = true;
                        }

                        if (nullable) {

                            if (follow.get(symbol).addAll(
                                    follow.get(name))) {

                                changed = true;
                            }
                        }
                    }
                }
            }

        } while (changed);
    }

    // Display results

    public static void display() {

        System.out.println("\nCONTEXT-FREE GRAMMAR");
        System.out.println("--------------------------------");

        for (String name : rules.keySet()) {

            List<String> productions = new ArrayList<>();

            for (String[] production : rules.get(name)) {
                productions.add(String.join(" ", production));
            }

            System.out.println(
                name + " -> " + String.join(" | ", productions)
            );
        }

        calculateFirst();
        calculateFollow();

        System.out.println("\nFIRST SETS");
        System.out.println("--------------------------------");

        for (String name : first.keySet()) {
            System.out.println(
                "FIRST(" + name + ") = " + first.get(name)
            );
        }

        System.out.println("\nFOLLOW SETS");
        System.out.println("--------------------------------");

        for (String name : follow.keySet()) {
            System.out.println(
                "FOLLOW(" + name + ") = " + follow.get(name)
            );
        }
    }
}
