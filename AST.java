
public class AST {

    public static TreeNode build(TreeNode node) {

        switch (node.value) {

            case "Program":
                TreeNode program = new TreeNode("Program");
                addStatements(node.children.get(0), program);
                return program;

            case "Stmt":
                return build(node.children.get(0));

            case "Decl":
                TreeNode decl = new TreeNode("Declaration");

                decl.addChild(build(node.children.get(0)));
                decl.addChild(build(node.children.get(1)));

                TreeNode init = node.children.get(2);

                if (!init.children.get(0).value.equals("epsilon")) {
                    decl.addChild(build(init.children.get(1)));
                }

                return decl;

            case "Assign":
                return binary("=",
                    build(node.children.get(0)),
                    build(node.children.get(2)));

            case "Loop":
                TreeNode loop = new TreeNode("for");

                loop.addChild(build(node.children.get(2)));
                loop.addChild(build(node.children.get(4)));
                loop.addChild(build(node.children.get(6)));

                TreeNode body = new TreeNode("Body");
                addStatements(node.children.get(9), body);
                loop.addChild(body);

                return loop;

            case "Cond":
                return binary(
                    node.children.get(1).children.get(0).value,
                    build(node.children.get(0)),
                    build(node.children.get(2)));

            case "Update":
                TreeNode update = new TreeNode(
                    node.children.get(1).children.get(0).value);

                update.addChild(build(node.children.get(0)));
                return update;

            case "Expr":
            case "Term":
                return fold(
                    build(node.children.get(0)),
                    node.children.get(1));

            case "Factor":
                if (node.children.size() == 3) {
                    return build(node.children.get(1));
                }

                return build(node.children.get(0));

            case "Type":
            case "id":
            case "num":
                return new TreeNode(
                    node.children.get(0).value);

            default:
                throw new IllegalArgumentException(
                    "Unexpected node: " + node.value);
        }
    }

    static void addStatements(TreeNode list, TreeNode parent) {

        if (list.children.get(0).value.equals("epsilon")) {
            return;
        }

        parent.addChild(build(list.children.get(0)));

        addStatements(list.children.get(1), parent);
    }

    static TreeNode fold(TreeNode left, TreeNode tail) {

        while (!tail.children.get(0).value.equals("epsilon")) {

            String operator = tail.children.get(0).value;

            TreeNode right = build(tail.children.get(1));

            left = binary(operator, left, right);

            tail = tail.children.get(2);
        }

        return left;
    }

    static TreeNode binary(String operator,
                           TreeNode left, TreeNode right) {

        TreeNode node = new TreeNode(operator);

        node.addChild(left);
        node.addChild(right);

        return node;
    }
}

