
import java.util.ArrayList;

public class TreeNode {

    String value;

    ArrayList<TreeNode> children;

    public TreeNode(String value) {

        this.value = value;
        children = new ArrayList<>();
    }

    public void addChild(TreeNode child) {

        children.add(child);
    }

    public void print(String indent) {

        System.out.println(indent + value);

        for (TreeNode child : children) {

            child.print(indent + "    ");
        }
    }
}

