
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import javax.swing.text.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;

public class CompilerGUI extends JFrame {

    final Color bg = new Color(15, 20, 29);
    final Color panel = new Color(25, 34, 48);
    final Color ink = new Color(226, 232, 240);
    final Color blue = new Color(37, 99, 235);
    final Color green = new Color(74, 222, 128);
    final Color red = new Color(248, 113, 113);

    final String example =
        "int sum = 0;\n"
        + "for (int i = 1; i <= 5; i++) {\n"
        + "    sum = sum + i * 2;\n"
        + "}";

    final String[] phases = {
        "Lexical Analysis",
        "Syntax Analysis",
        "Semantic Analysis",
        "Intermediate Code",
        "IR Optimization",
        "Target Code",
        "Target Optimization"
    };

    JTextPane source = new JTextPane();
    JTextArea numbers = new JTextArea("1");

    JTextArea[] outputs = new JTextArea[7];
    JButton[] nav = new JButton[7];

    JPanel cards = new JPanel(new CardLayout());

    JLabel status = new JLabel("Ready to compile");
    JLabel heading = new JLabel();

    DefaultTableModel tokenModel =
        model("Lexeme", "Type", "Line", "Column");

    DefaultTableModel symbolModel =
        model("Identifier", "Type", "Line");

    JTree parseTree = new JTree();
    JTree astTree = new JTree();

    boolean highlightPending;

    public CompilerGUI() {

        setTitle("Compiler Lab | Systems Programming");
        setSize(1250, 850);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(
            new BorderLayout(16, 16)
        );

        root.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        setContentPane(root);

        // HEADER

        JLabel title = new JLabel("COMPILER LAB");

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 30)
        );

        JPanel header = new JPanel(new GridLayout(2, 1));

        header.add(title);

        header.add(new JLabel(
            "SYSTEMS PROGRAMMING / 7 COMPILER PHASES"
        ));

        root.add(header, BorderLayout.NORTH);

        // SIDEBAR

        JPanel sidebar = new JPanel(
            new GridLayout(0, 1, 0, 8)
        );

        sidebar.setBackground(panel);

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(14, 12, 14, 12)
        );

        sidebar.add(new JLabel("COMPILER PHASES"));

        for (int i = 0; i < 7; i++) {

            final int index = i;

            nav[i] = button(
                (i + 1) + ". " + phases[i], panel
            );

            nav[i].setHorizontalAlignment(
                SwingConstants.LEFT
            );

            nav[i].addActionListener(e -> select(index));

            sidebar.add(nav[i]);
        }

        JPanel left = new JPanel(new BorderLayout());

        left.setBackground(panel);
        left.add(sidebar, BorderLayout.NORTH);
        left.setPreferredSize(new Dimension(225, 0));

        root.add(left, BorderLayout.WEST);

        // SOURCE CODE EDITOR

        source.setFont(
            new Font("Consolas", Font.PLAIN, 16)
        );

        source.setBackground(bg);
        source.setForeground(ink);
        source.setCaretColor(ink);

        numbers.setFont(source.getFont());
        numbers.setEditable(false);
        numbers.setBackground(panel);

        numbers.setForeground(
            new Color(148, 163, 184)
        );

        numbers.setBorder(
            BorderFactory.createEmptyBorder(3, 8, 3, 8)
        );

        JScrollPane editorScroll = scroll(source);

        editorScroll.setRowHeaderView(numbers);

        source.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    refreshEditor();
                }

                public void removeUpdate(DocumentEvent e) {
                    refreshEditor();
                }

                public void changedUpdate(DocumentEvent e) {
                }
            }
        );

        source.setText(example);

        JPanel editor = new JPanel(
            new BorderLayout(8, 8)
        );

        editor.add(
            new JLabel("SOURCE CODE"),
            BorderLayout.NORTH
        );

        editor.add(editorScroll, BorderLayout.CENTER);

        // BUTTONS

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        JButton compile = button("Compile", blue);
        JButton clear = button("Clear", panel);
        JButton load = button("Load Example", panel);

        actions.add(compile);
        actions.add(clear);
        actions.add(load);

        editor.add(actions, BorderLayout.SOUTH);

        compile.addActionListener(e -> compileCode());

        clear.addActionListener(e -> {

            source.setText("");

            resetResults();

            select(0);

            setStatus("Ready", ink);
        });

        load.addActionListener(e -> {

            source.setText(example);

            resetResults();

            select(0);

            setStatus("Example loaded", ink);
        });

        // COMPILER PHASES

        for (int i = 0; i < 7; i++) {

            outputs[i] = new JTextArea();

            outputs[i].setEditable(false);

            outputs[i].setFont(
                new Font("Consolas", Font.PLAIN, 14)
            );

            outputs[i].setBackground(bg);
            outputs[i].setForeground(ink);

            outputs[i].setMargin(
                new Insets(8, 8, 8, 8)
            );

            JTabbedPane detail = new JTabbedPane();

            detail.addTab(
                "Output", scroll(outputs[i])
            );

            // LEXICAL ANALYSIS TABLES

            if (i == 0) {

                detail.addTab(
                    "Token Table",
                    scroll(table(tokenModel))
                );

                detail.addTab(
                    "Symbol Table",
                    scroll(table(symbolModel))
                );
            }

            // SYNTAX ANALYSIS TREES

            if (i == 1) {

                detail.addTab(
                    "Parse Tree", scroll(parseTree)
                );

                detail.addTab(
                    "AST", scroll(astTree)
                );
            }

            cards.add(detail, String.valueOf(i));
        }

        // RESULTS PANEL

        JPanel result = new JPanel(
            new BorderLayout(8, 8)
        );

        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 18)
        );

        result.add(heading, BorderLayout.NORTH);
        result.add(cards, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            editor,
            result
        );

        split.setResizeWeight(0.30);
        split.setDividerLocation(220);
        split.setBorder(null);

        root.add(split, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);

        resetResults();
        select(0);
    }

    // TABLE MODEL

    DefaultTableModel model(String... cols) {

        return new DefaultTableModel(cols, 0) {

            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // TABLE DESIGN

    JTable table(DefaultTableModel m) {

        JTable t = new JTable(m);

        t.setRowHeight(28);
        t.setFillsViewportHeight(true);

        t.setBackground(bg);
        t.setForeground(ink);
        t.setGridColor(panel);

        t.getTableHeader().setBackground(panel);
        t.getTableHeader().setForeground(ink);

        return t;
    }

    // SCROLL PANE

    JScrollPane scroll(Component c) {

        JScrollPane s = new JScrollPane(c);

        s.setBorder(
            BorderFactory.createLineBorder(panel)
        );

        s.getViewport().setBackground(bg);

        return s;
    }

    // BUTTON DESIGN

    JButton button(String text, Color color) {

        JButton b = new JButton(text);

        b.setBackground(color);
        b.setForeground(ink);
        b.setFocusPainted(false);
        b.setOpaque(true);

        b.setBorder(
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        return b;
    }

    // SELECT COMPILER PHASE

    void select(int i) {

        ((CardLayout) cards.getLayout()).show(
            cards, String.valueOf(i)
        );

        heading.setText(
            (i + 1) + " / " + phases[i]
        );

        for (int j = 0; j < 7; j++) {

            nav[j].setBackground(
                j == i ? blue : panel
            );
        }
    }

    // STATUS BAR

    void setStatus(String s, Color c) {

        status.setText(s);
        status.setForeground(c);
    }

    // LINE NUMBERS AND SYNTAX HIGHLIGHTING

    void refreshEditor() {

        if (highlightPending) {
            return;
        }

        highlightPending = true;

        SwingUtilities.invokeLater(() -> {

            highlightPending = false;

            String text = source.getText();

            StringBuilder n = new StringBuilder();

            for (int i = 1;
                 i <= text.split("\n", -1).length;
                 i++) {

                n.append(i).append('\n');
            }

            numbers.setText(n.toString());

            StyledDocument d =
                source.getStyledDocument();

            SimpleAttributeSet normal =
                new SimpleAttributeSet();

            StyleConstants.setForeground(normal, ink);

            d.setCharacterAttributes(
                0, d.getLength(), normal, true
            );

            Matcher m = Pattern.compile(
                "\\b(?:int|float|for)\\b"
                + "|\\b\\d+(?:\\.\\d+)?\\b"
                + "|[+*/%=<>!-]+"
            ).matcher(text);

            while (m.find()) {

                SimpleAttributeSet a =
                    new SimpleAttributeSet();

                Color color;

                if (Character.isLetter(
                        m.group().charAt(0))) {

                    color = new Color(96, 165, 250);

                } else if (Character.isDigit(
                        m.group().charAt(0))) {

                    color = green;

                } else {

                    color = new Color(251, 191, 36);
                }

                StyleConstants.setForeground(a, color);

                d.setCharacterAttributes(
                    m.start(),
                    m.end() - m.start(),
                    a,
                    true
                );
            }
        });
    }

    // RESET RESULTS

    void resetResults() {

        for (JTextArea a : outputs) {
            a.setText("");
        }

        tokenModel.setRowCount(0);
        symbolModel.setRowCount(0);

        parseTree.setModel(
            new DefaultTreeModel(
                new DefaultMutableTreeNode("No parse tree")
            )
        );

        astTree.setModel(
            new DefaultTreeModel(
                new DefaultMutableTreeNode("No AST")
            )
        );
    }

    // COMPILE SOURCE CODE

    void compileCode() {

        resetResults();

        String code = source.getText();

        if (code.trim().isEmpty()) {

            setStatus(
                "Please enter source code",
                Color.ORANGE
            );

            return;
        }

        ByteArrayOutputStream buffer =
            new ByteArrayOutputStream();

        PrintStream original = System.out;

        boolean success = false;
        boolean lexicalError = false;
        boolean internalError = false;

        int errorPhase = 0;

        try (PrintStream capture =
                 new PrintStream(buffer)) {

            System.setOut(capture);

            ArrayList<Token> tokens =
                Lexer.analyze(code);

            System.out.println("\nTOKEN STREAM");

            for (Token t : tokens) {

                tokenModel.addRow(new Object[] {
                    t.lexeme,
                    t.type,
                    t.line,
                    t.column
                });

                System.out.print(t.lexeme + " ");

                if ("Lexical Error".equals(t.type)) {

                    lexicalError = true;
                }
            }

            System.out.println(
                "\nTotal Tokens: " + tokens.size()
            );

            if (!lexicalError) {

                errorPhase = 1;

                Grammar.display();

                ParsingTable.build();

                success = Parser.parse(tokens);

            } else {

                System.out.println(
                    "Compilation stopped due to lexical errors."
                );
            }

        } catch (Exception e) {

            success = false;
            internalError = true;

            original.println(e);

            try {

                buffer.write(
                    ("\nINTERNAL ERROR: " + e + "\n")
                    .getBytes()
                );

            } catch (IOException ignored) {
            }

        } finally {

            System.setOut(original);
        }

        String result = buffer.toString();

        distribute(result);

        // CORRECT ERROR PHASE SELECTION

        if (lexicalError) {

            errorPhase = 0;
            success = false;

        } else if (
            result.contains("Syntax Analysis: REJECTED")
            || result.contains("Syntax Analysis: FAILED")
        ) {

            errorPhase = 1;
            success = false;

        } else if (
            result.contains("Semantic Analysis: FAILED")
        ) {

            errorPhase = 2;
            success = false;

        } else if (
            !success
            && !result.contains("Syntax Analysis: ACCEPTED")
        ) {

            errorPhase = 1;
        }

        // FINAL COMPILATION STATUS

        if (internalError) {

            setStatus("Internal Compiler Error", red);

            select(errorPhase);

        } else if (success) {

            setStatus(
                "COMPILATION COMPLETED SUCCESSFULLY",
                green
            );

            select(0);

        } else {

            setStatus("Compilation Failed", red);

            select(errorPhase);

            // Display the error at the end of the output

            outputs[errorPhase].setCaretPosition(
                outputs[errorPhase].getDocument().getLength()
            );
        }
    }

    // DISTRIBUTE COMPILER OUTPUT

    void distribute(String result) {

        int phase = 0;
        boolean symbols = false;
        int tree = 0;

        ArrayList<String> p = new ArrayList<>();
        ArrayList<String> a = new ArrayList<>();

        for (String line : result.split("\\R")) {

            String h = line.trim();

            // SYMBOL TABLE

            if (h.equals("SYMBOL TABLE")) {

                symbols = true;

            } else if (
                h.equals("LEXICAL ERROR REPORT")
                || h.equals("TOKEN STREAM")
                || h.equals("CONTEXT-FREE GRAMMAR")
            ) {

                symbols = false;
            }

            if (symbols) {

                Matcher m = Pattern.compile(
                    "^\\s*(.*?)\\s*\\|\\s*(.*?)"
                    + "\\s*\\|\\s*Line:\\s*(\\d+)\\s*$"
                ).matcher(line);

                if (m.matches()) {

                    symbolModel.addRow(new Object[] {
                        m.group(1),
                        m.group(2),
                        m.group(3)
                    });
                }
            }

            switch (h) {

                case "CONTEXT-FREE GRAMMAR":
                case "FIRST SETS":
                case "FOLLOW SETS":
                case "LL(1) PARSING TABLE":
                case "LL(1) PARSING STEPS":

                    phase = 1;
                    tree = 0;
                    break;

                case "PARSE TREE":

                    phase = 1;
                    tree = 1;
                    break;

                case "ABSTRACT SYNTAX TREE (AST)":

                    phase = 1;
                    tree = 2;
                    break;

                case "SEMANTIC ANALYSIS":

                    phase = 2;
                    tree = 0;
                    break;

                case "INTERMEDIATE CODE":

                    phase = 3;
                    tree = 0;
                    break;

                case "OPTIMIZED INTERMEDIATE CODE":

                    phase = 4;
                    tree = 0;
                    break;

                case "TARGET CODE":

                    phase = 5;
                    tree = 0;
                    break;

                case "OPTIMIZED TARGET CODE":

                    phase = 6;
                    tree = 0;
                    break;

                default:

                    if (h.startsWith("Syntax Analysis:")) {

                        phase = 1;
                        tree = 0;

                    } else if (
                        h.startsWith("Semantic Analysis:")
                    ) {

                        phase = 2;
                        tree = 0;

                    } else if (
                        !h.isEmpty()
                        && !h.matches("-+")
                        && !h.startsWith("INTERNAL ERROR")
                    ) {

                        if (tree == 1) {
                            p.add(line);
                        }

                        if (tree == 2) {
                            a.add(line);
                        }
                    }
            }

            outputs[phase].append(line + "\n");
        }

        for (JTextArea o : outputs) {

            o.setCaretPosition(0);
        }

        buildTree(parseTree, p);
        buildTree(astTree, a);
    }

    // BUILD VISUAL TREES

    void buildTree(
            JTree tree,
            ArrayList<String> lines) {

        if (lines.isEmpty()) {
            return;
        }

        DefaultMutableTreeNode root =
            new DefaultMutableTreeNode(
                lines.get(0).trim()
            );

        ArrayList<DefaultMutableTreeNode> nodes =
            new ArrayList<>();

        ArrayList<Integer> depths =
            new ArrayList<>();

        nodes.add(root);
        depths.add(0);

        for (int i = 1; i < lines.size(); i++) {

            String s = lines.get(i);

            int depth = 0;

            while (depth < s.length()
                && Character.isWhitespace(
                    s.charAt(depth))) {

                depth++;
            }

            while (nodes.size() > 1
                && depth <= depths.get(depths.size() - 1)) {

                nodes.remove(nodes.size() - 1);

                depths.remove(depths.size() - 1);
            }

            DefaultMutableTreeNode child =
                new DefaultMutableTreeNode(s.trim());

            nodes.get(nodes.size() - 1).add(child);

            nodes.add(child);
            depths.add(depth);
        }

        tree.setModel(new DefaultTreeModel(root));

        tree.setBackground(bg);

        DefaultTreeCellRenderer r =
            new DefaultTreeCellRenderer();

        r.setBackgroundNonSelectionColor(bg);
        r.setTextNonSelectionColor(ink);
        r.setBackgroundSelectionColor(blue);
        r.setTextSelectionColor(Color.WHITE);

        tree.setCellRenderer(r);

        for (int i = 0; i < tree.getRowCount(); i++) {

            tree.expandRow(i);
        }
    }

    // MAIN METHOD

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
                );

            } catch (Exception ignored) {
            }

            Color bg = new Color(15, 20, 29);
            Color panel = new Color(25, 34, 48);
            Color ink = new Color(226, 232, 240);

            UIManager.put("Panel.background", bg);

            UIManager.put("Label.foreground", ink);

            UIManager.put("Tree.background", bg);
            UIManager.put("Tree.foreground", ink);

            UIManager.put("TabbedPane.background", panel);
            UIManager.put("TabbedPane.foreground", ink);

            UIManager.put(
                "TabbedPane.selected",
                new Color(37, 99, 235)
            );

            UIManager.put(
                "TabbedPane.contentAreaColor", bg
            );

            UIManager.put(
                "ScrollBar.background", panel
            );

            UIManager.put(
                "ScrollBar.thumb",
                new Color(71, 85, 105)
            );

            UIManager.put("SplitPane.background", bg);

            new CompilerGUI().setVisible(true);
        });
    }
}

