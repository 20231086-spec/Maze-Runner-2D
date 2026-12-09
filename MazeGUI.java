import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MazeGUI extends JPanel implements KeyListener {
    Maze myMap;
    int movesTaken = 0, maxMoves = 100, hp = 3, wallHits = 0;
    String statusMsg = "방향키(↑↓←→) 또는 WASD로 이동하세요!";

    public MazeGUI(int level) {
        myMap = new Maze(level);
        maxMoves = (level == 1) ? 120 : (level == 3) ? 80 : 100;
        setPreferredSize(new Dimension(500, 560));
        setBackground(new Color(15, 23, 42));
        setFocusable(true);
        addKeyListener(this);
     
        javax.swing.Timer timer = new javax.swing.Timer(1500, e -> {
            if (myMap.moveMonsterAndCheckHit()) {
                hp--;
                statusMsg = "몬스터(M)에게 잡혀 체력이 1 깎였습니다!";
            }
            repaint();
            if (hp <= 0) {
                ((javax.swing.Timer) e.getSource()).stop();
                JOptionPane.showMessageDialog(this, "몬스터에게 잡혀 체력이 떨어졌습니다! 게임 오버!");
                System.exit(0);
            }
        });
        timer.start();
    }
    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Malgun Gothic", Font.BOLD, 15));
        String hearts = "♥".repeat(Math.max(0, hp)) + "♡".repeat(Math.max(0, 3 - hp));
        g.drawString("체력: " + hearts + "   남은 기회: " + (maxMoves - movesTaken) + "회", 20, 30);
        g.drawString("횃불(T): " + (myMap.getHasTorch() ? "보유" : "없음") + "  |  열쇠(K): " + (myMap.getHasKey() ? "보유" : "없음"), 20, 55);

        String[] rows = myMap.getWebMapString().replace("\\n", "\n").split("\n");
        int size = 23;
        for (int r = 0; r < 20; r++) {
            for (int c = 0; c < 20; c++) {
                char ch = (r < rows.length && c < rows[r].length()) ? rows[r].charAt(c) : '?';
                int x = 20 + c * size;
                int y = 75 + r * size;

                if (ch == '?') { g.setColor(new Color(30, 41, 59)); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == '.') { g.setColor(new Color(51, 65, 85)); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == '-' || ch == '|') { g.setColor(new Color(59, 130, 246)); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == '*') { g.setColor(new Color(71, 85, 105)); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == '0') { g.setColor(new Color(239, 68, 68)); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == 'T') { g.setColor(Color.ORANGE); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == 'K') { g.setColor(Color.YELLOW); g.fillRect(x, y, size - 1, size - 1); }
                else if (ch == 'x') {
                    g.setColor(new Color(71, 85, 105)); g.fillRect(x, y, size - 1, size - 1);
                    g.setColor(new Color(34, 197, 94)); g.fillOval(x + 3, y + 3, size - 7, size - 7);
                }
                if (r == myMap.getMonRow() && c == myMap.getMonCol() && ch != '?') {
                    g.setColor(new Color(168, 85, 247));
                    g.fillOval(x + 2, y + 2, size - 5, size - 5);
                    g.setColor(Color.WHITE);
                    g.drawString("M", x + 6, y + 16);
                }
            }
        }
        g.setColor(Color.YELLOW);
        g.drawString(statusMsg, 20, 550);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        String dir = "";
        if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) dir = "U";
        else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) dir = "D";
        else if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) dir = "L";
        else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) dir = "R";
        if (dir.isEmpty()) return;

        boolean prevTorch = myMap.getHasTorch();
        boolean prevKey = myMap.getHasKey();
        boolean moved = false;
        if (dir.equals("R") && myMap.canIMoveRight()) { myMap.moveRight(); moved = true; }
        else if (dir.equals("L") && myMap.canIMoveLeft()) { myMap.moveLeft(); moved = true; }
        else if (dir.equals("U") && myMap.canIMoveUp()) { myMap.moveUp(); moved = true; }
        else if (dir.equals("D") && myMap.canIMoveDown()) { myMap.moveDown(); moved = true; }

        if (moved) {
            movesTaken++;
            statusMsg = "이동했습니다!";
        } else if (myMap.isThereAPit(dir)) {
            int ans = JOptionPane.showConfirmDialog(this, "앞에 함정이 있습니다! 뛰어넘을까요?", "함정 발견", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) {
                myMap.jumpOverPit(dir);
                statusMsg = "함정을 뛰어넘었습니다!";
            } else {
                statusMsg = "함정을 피해 제자리에 멈췄습니다.";
            }
        } else {
            wallHits++;
            if (wallHits >= 3) {
                hp--; wallHits = 0;
                statusMsg = "벽에 3번 부딪혀 체력이 1 깎였습니다!";
            } else {
                statusMsg = "벽에 부딪혔습니다! (" + wallHits + "/3회 경고)";
            }
        }
        if (!prevTorch && myMap.getHasTorch()) {
            statusMsg = "횃불(T)을 획득했습니다! 시야가 넓어집니다!";
        } else if (!prevKey && myMap.getHasKey()) {
            statusMsg = "열쇠(K)를 획득했습니다! 이제 출구로 나갈 수 있습니다!";
        } else {
            String[] r = myMap.getWebMapString().replace("\\n", "\n").split("\n");
            if (r.length > 10 && r[10].length() > 19 && r[10].charAt(19) == 'x' && !myMap.getHasKey()) {
                statusMsg = "출구가 잠겨 있습니다! 먼저 열쇠(K)를 찾아오세요!";
            }
        }
        repaint();

        if (myMap.getRawWin()) {
            JOptionPane.showMessageDialog(this, "축하합니다! " + movesTaken + "번 만에 탈출했습니다!");
            System.exit(0);
        } else if (hp <= 0 || movesTaken >= maxMoves) {
            JOptionPane.showMessageDialog(this, "게임 오버!");
            System.exit(0);
        }
    }

    public void keyTyped(KeyEvent e) {}
    public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        String[] options = {"1. 쉬움 (안개X)", "2. 보통 (5x5)", "3. 어려움 (3x3)"};
        int choice = JOptionPane.showOptionDialog(null, "난이도를 선택하세요!", "Maze Runner 2D",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        int level = (choice == 0) ? 1 : (choice == 2) ? 3 : 2;

        JFrame frame = new JFrame("Maze Runner 2D");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new MazeGUI(level));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
