import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class CrosswordSolverGUI_Clickable extends JFrame {

    static final int SIZE = 10;
    JButton[][] cells = new JButton[SIZE][SIZE];
    char[][] grid = new char[SIZE][SIZE];
    JTextField wordsField = new JTextField();

    public CrosswordSolverGUI_Clickable() {
        setTitle("Crossword Puzzle Solver");
        setSize(550, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE));
        Font font = new Font("Arial", Font.BOLD, 18);

        // Initialize grid
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                JButton btn = new JButton("");
                btn.setFont(font);
                btn.setBackground(Color.WHITE);
                btn.setFocusPainted(false);
                grid[i][j] = '-';

                int r = i, c = j;
                btn.addActionListener(e -> toggleCell(btn, r, c));

                cells[i][j] = btn;
                gridPanel.add(btn);
            }
        }

        JButton solveBtn = new JButton("Solve Crossword");
        solveBtn.addActionListener(e -> solve());

        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.add(new JLabel("Words (comma separated):"));
        bottom.add(wordsField);
        bottom.add(solveBtn);

        add(gridPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    void toggleCell(JButton btn, int r, int c) {
        if (grid[r][c] == '-') {
            btn.setBackground(Color.BLACK);
            btn.setText("");
            grid[r][c] = '+';
        } else {
            btn.setBackground(Color.WHITE);
            btn.setText("");
            grid[r][c] = '-';
        }
    }

    void solve() {
        try {
            String[] words = wordsField.getText().toUpperCase().split(",");
            Arrays.sort(words, (a, b) -> b.length() - a.length());

            char[][] copy = deepCopy(grid);

            if (solveCrossword(copy, words, 0)) {
                updateUI(copy);
            } else {
                JOptionPane.showMessageDialog(this, "No solution found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    void updateUI(char[][] g) {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (g[i][j] == '+') {
                    cells[i][j].setBackground(Color.BLACK);
                    cells[i][j].setText("");
                } else {
                    cells[i][j].setBackground(Color.WHITE);
                    cells[i][j].setText(g[i][j] == '-' ? "" : String.valueOf(g[i][j]));
                }
            }
        }
    }

    char[][] deepCopy(char[][] src) {
        char[][] copy = new char[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++)
            copy[i] = src[i].clone();
        return copy;
    }

    boolean solveCrossword(char[][] g, String[] w, int idx) {
        if (idx == w.length) return true;
        String word = w[idx];

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (canH(g, word, r, c)) {
                    boolean[] f = placeH(g, word, r, c);
                    if (solveCrossword(g, w, idx + 1)) return true;
                    removeH(g, r, c, f);
                }
                if (canV(g, word, r, c)) {
                    boolean[] f = placeV(g, word, r, c);
                    if (solveCrossword(g, w, idx + 1)) return true;
                    removeV(g, r, c, f);
                }
            }
        }
        return false;
    }

    boolean canH(char[][] g, String w, int r, int c) {
        if (c + w.length() > SIZE) return false;
        if (c > 0 && g[r][c - 1] != '+') return false;
        if (c + w.length() < SIZE && g[r][c + w.length()] != '+') return false;

        for (int i = 0; i < w.length(); i++)
            if (g[r][c + i] != '-' && g[r][c + i] != w.charAt(i))
                return false;

        return true;
    }

    boolean canV(char[][] g, String w, int r, int c) {
        if (r + w.length() > SIZE) return false;
        if (r > 0 && g[r - 1][c] != '+') return false;
        if (r + w.length() < SIZE && g[r + w.length()][c] != '+') return false;

        for (int i = 0; i < w.length(); i++)
            if (g[r + i][c] != '-' && g[r + i][c] != w.charAt(i))
                return false;

        return true;
    }

    boolean[] placeH(char[][] g, String w, int r, int c) {
        boolean[] f = new boolean[w.length()];
        for (int i = 0; i < w.length(); i++) {
            if (g[r][c + i] == '-') {
                g[r][c + i] = w.charAt(i);
                f[i] = true;
            }
        }
        return f;
    }

    boolean[] placeV(char[][] g, String w, int r, int c) {
        boolean[] f = new boolean[w.length()];
        for (int i = 0; i < w.length(); i++) {
            if (g[r + i][c] == '-') {
                g[r + i][c] = w.charAt(i);
                f[i] = true;
            }
        }
        return f;
    }

    void removeH(char[][] g, int r, int c, boolean[] f) {
        for (int i = 0; i < f.length; i++)
            if (f[i]) g[r][c + i] = '-';
    }

    void removeV(char[][] g, int r, int c, boolean[] f) {
        for (int i = 0; i < f.length; i++)
            if (f[i]) g[r + i][c] = '-';
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new CrosswordSolverGUI_Clickable().setVisible(true));
    }
}
