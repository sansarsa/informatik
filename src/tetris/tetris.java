package tetris;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class tetris extends JPanel implements ActionListener {
    static final int COLS = 10, ROWS = 20, CELL = 28;
    static final int[][][] SHAPES = {
        {{0,0},{1,0},{0,1},{1,1}}, // O
        {{0,1},{1,1},{2,1},{3,1}}, // I
        {{1,0},{0,1},{1,1},{2,1}}, // T
        {{0,0},{0,1},{1,1},{2,1}}, // J
        {{2,0},{0,1},{1,1},{2,1}}, // L
        {{1,0},{2,0},{0,1},{1,1}}, // S
        {{0,0},{1,0},{1,1},{2,1}}  // Z
    };
    static final Color[] COLORS = {
        Color.YELLOW, Color.CYAN, Color.MAGENTA,
        Color.BLUE, Color.ORANGE, Color.GREEN, Color.RED
    };

    int[][] board = new int[ROWS][COLS];
    int[][] piece;
    int px, py, colorIdx, score;
    boolean gameOver;
    Timer timer = new Timer(450, this);
    Random rng = new Random();

    public tetris() {
        setPreferredSize(new Dimension(COLS * CELL, ROWS * CELL));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (gameOver) return;
                if (e.getKeyCode() == KeyEvent.VK_LEFT && fits(piece, px - 1, py)) px--;
                else if (e.getKeyCode() == KeyEvent.VK_RIGHT && fits(piece, px + 1, py)) px++;
                else if (e.getKeyCode() == KeyEvent.VK_DOWN) stepDown();
                else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    int[][] rot = rotate(piece);
                    if (fits(rot, px, py)) piece = rot;
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    while (fits(piece, px, py + 1)) py++;
                    lockAndSpawn();
                }
                repaint();
            }
        });
        spawn();
        timer.start();
    }

    void spawn() {
        int idx = rng.nextInt(SHAPES.length);
        colorIdx = idx + 1;
        piece = copy(SHAPES[idx]);
        px = COLS / 2 - 2;
        py = 0;
        if (!fits(piece, px, py)) {
            gameOver = true;
            timer.stop();
        }
    }

    int[][] rotate(int[][] p) {
        int[][] r = new int[p.length][2];
        for (int i = 0; i < p.length; i++) {
            r[i][0] = p[i][1];
            r[i][1] = 2 - p[i][0];
        }
        return r;
    }

    int[][] copy(int[][] p) {
        int[][] c = new int[p.length][2];
        for (int i = 0; i < p.length; i++) c[i] = p[i].clone();
        return c;
    }

    boolean fits(int[][] p, int nx, int ny) {
        for (int[] b : p) {
            int x = nx + b[0], y = ny + b[1];
            if (x < 0 || x >= COLS || y >= ROWS) return false;
            if (y >= 0 && board[y][x] != 0) return false;
        }
        return true;
    }

    void stepDown() {
        if (fits(piece, px, py + 1)) py++;
        else lockAndSpawn();
    }

    void lockAndSpawn() {
        for (int[] b : piece) {
            int x = px + b[0], y = py + b[1];
            if (y >= 0 && y < ROWS && x >= 0 && x < COLS) board[y][x] = colorIdx;
        }
        clearLines();
        spawn();
    }

    void clearLines() {
        int cleared = 0;
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) if (board[r][c] == 0) full = false;
            if (full) {
                cleared++;
                for (int rr = r; rr > 0; rr--) board[rr] = board[rr - 1].clone();
                board[0] = new int[COLS];
                r++;
            }
        }
        score += cleared * 100;
    }

    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            stepDown();
            repaint();
        }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] != 0) drawCell(g, c, r, COLORS[board[r][c] - 1]);
            }
        }
        if (!gameOver && piece != null) {
            for (int[] b : piece) drawCell(g, px + b[0], py + b[1], COLORS[colorIdx - 1]);
        }
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 20);
        if (gameOver) g.drawString("GAME OVER", COLS * CELL / 2 - 35, ROWS * CELL / 2);
    }

    void drawCell(Graphics g, int x, int y, Color col) {
        if (y < 0) return;
        g.setColor(col);
        g.fillRect(x * CELL, y * CELL, CELL - 1, CELL - 1);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Tetris");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new tetris());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
