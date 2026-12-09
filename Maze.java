/**
 * This is the Maze class. It has all of the methods and information needed
 * to build a specific maze and have a MazeRunner get from the start to the end.
 * There are pits and walls that block the path of the user. If the user attempts to
 * move through a wall or a pit Maze throws an exception and terminates the program.
 * The MazeRunner class should never throw an exception.
 */

public class Maze {
    private char[][] myMap;
    private char[][] solution;
    private int row;
    private int col;
    private boolean fogMode = true;           // 안개 모드 켜기
    private int visionRadius = 2;             // 내 주변 2칸(5x5)만 보임
    private boolean hasTorch = false;         // 횃불 먹었는지 여부
    private boolean hasKey = false;           // 열쇠 먹었는지 여부
    private int torchRow = 5, torchCol = 4;   // 횃불 위치
    private int keyRow = 1, keyCol = 15;      // 열쇠 위치
    private int monRow = 3, monCol = 9, monDir = 1;

    /**
     * Instantiate a new Maze object.
     */
    public Maze() {
        this(2); // 기본값은 2(보통)
    }

    public Maze(int level) {
        row = 1;
        col = 0;
        myMap = new char[20][20];
        solution = new char[20][20];
        fillMap(myMap);
        fillMap(solution);

        if (level == 1) {          // 쉬움: 안개 없음, 쉬운 맵
            fogMode = false;
            torchRow = 1; torchCol = 5;
            keyRow = 5; keyCol = 10;
            monRow = 10; monCol = 12;
            fillMap(myMap);
            fillEasySolution();
        } else if (level == 3) {   // 어려움: 3x3 좁은 안개, 새 지그재그 맵
            fogMode = true;
            visionRadius = 1;
            torchRow = 7; torchCol = 4;
            keyRow = 3; keyCol = 12;
            monRow = 15; monCol = 6;
            fillMap(myMap);
            fillHardSolution();
        } else {                   // 보통: 5x5 안개, 기존 맵
            fogMode = true;
            visionRadius = 2;
            monRow = 3; monCol = 9;
            fillSolution();
        }
    }

    private void fillMap(char[][] map) {
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                map[i][j] = '.';
            }
        }
        
        
        myMap[row][col] = 'x';
        myMap[torchRow][torchCol] = 'T';   // 지도에 횃불(T) 표시
        myMap[keyRow][keyCol] = 'K';       // 지도에 열쇠(K) 표시
    }

    /**
     * Display the maze. Dots represent unexplored spaces, x is your current position,
     * - and | are walls, 0 are pits, and * are explored spaces.
     */
    public void printMap() {
        printMap(myMap);
    }

    private void printMap(char[][] map) {
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                if (fogMode && (Math.abs(row - i) > visionRadius || Math.abs(col - j) > visionRadius)) {
                    System.out.print("? ");
                } else {
                    System.out.print(map[i][j] + " ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    private boolean isThereAPit(int rowMove, int colMove) {
        if (col + colMove >= 20 || col + colMove < 0 ||
                row + rowMove >= 20 || row + rowMove < 0  ) {
            return false;
        } else if (solution[row + rowMove][col + colMove] == '0') {
            myMap[row+rowMove][col+colMove] = '0';
            return true;
        } else {
            return false;
        }
    }

    /**
     * Determines if there is a pit in the direction given.
     * @param dir the direction given ("R", "L", "U", or "D").
     * @return true if there is a pit, false otherwise.
     */
    public boolean isThereAPit(String dir) {
        if(dir.equals("R")) {
            return isThereAPit(0, 1);
        } else if (dir.equals("L")) {
            return isThereAPit(0,-1);
        } else if (dir.equals("U")) {
            return isThereAPit(-1, 0);
        } else if(dir.equals("D")) {
            return isThereAPit(1, 0);
        } else {
            throw new IllegalArgumentException("I didn't understand the direction you entered");
        }
    }

    /**
     * Jumps over a pit in the direction given. Moves your character two spaces.
     * Does nothing if there is no pit in that direction.
     * @param dir the directions given ("R", "L", "U", or "D").
     */
    public void jumpOverPit(String dir) {
        if(isThereAPit(dir)) {
            if(dir.equals("R")) {
                move(0, 2);
            } else if (dir.equals("L")) {
                move(0, -2);
            } else if (dir.equals("U")) {
                move(-2, 0);
            } else if(dir.equals("D")) {
                move(2, 0);
            }
        }
    }

    private boolean canMove(int rowMove, int colMove) {
        if (col + colMove >= 20 || col + colMove < 0 ||
                row + rowMove >= 20 || row + rowMove < 0) {
            return false;
        }
        else if (solution[row + rowMove][col + colMove] == '*') {
            myMap[row+rowMove][col+colMove] = '*';
            return true;
        } else if (solution[row + rowMove][col + colMove] == '0') {
            myMap[row+rowMove][col+colMove] = '*';
            return false;
        } else {
            myMap[row+rowMove][col+colMove] = '-';
            return false;
        }
    }

    /**
     * Determines if your character can move right.
     * @return true if there are no obstacles to the right.
     */
    public boolean canIMoveRight() {
        return canMove(0,1);
    }

    /**
     * Determines if your character can move left.
     * @return true if there are no obstacles to the left.
     */
    public boolean canIMoveLeft() {
        return canMove(0,-1);
    }

    /**
     * Determines if your character can move up.
     * @return true if there are no obstacles above.
     */
    public boolean canIMoveUp() {
        return canMove(-1,0);
    }

    /**
     * Determines if your character can move down.
     * @return true if there are no obstacles below.
     */
    public boolean canIMoveDown() {
        return canMove(1,0);
    }

   
    private void move(int rowMove, int colMove) {
        if(canMove(rowMove, colMove)) {
            myMap[row][col] = '*';
            row += rowMove;
            col += colMove;
            if(solution[row][col] == '0') {
                throw new IllegalArgumentException("Oh NOOOOO you fell into a pit!");
            }
            myMap[row][col] = 'x';
            if (row == torchRow && col == torchCol && !hasTorch) {
                hasTorch = true;
                visionRadius = 4;
                System.out.println("🔥 횃불(T)을 획득했습니다! 시야가 넓어집니다!");
            }
            if (row == keyRow && col == keyCol && !hasKey) {
                hasKey = true;
                System.out.println("🔑 열쇠(K)를 획득했습니다! 이제 출구로 나갈 수 있습니다!");
            }
        } else {
            throw new IllegalArgumentException("ERROR: You cannot move that way");
        }
        
        //printMap(myMap);
    }

    /**
     * Moves your character one space right.
     */
    public void moveRight() {
        move(0, 1);
    }

    /**
     * Moves your character one space left.
     */
    public void moveLeft() {
        move(0, -1);
    }

    /**
     * Moves your character one space down.
     */
    public void moveUp() {
        move(-1, 0);
    }

    /**
     * Moves your character one space up.
     */
    public void moveDown() {
        move(1, 0);
    }

    private void fillSolution() {
        for (int i = 0; i < 6; i++) {
            solution[0][i] = '-';
        }
        for (int i = 0; i < 5; i++) {
            solution[1][i] = '*';
        }
        for (int i = 2; i < 20; i++) {
            solution[i][4] = '*';
        }
        solution[19][4] = '-';
        solution[1][5] = '|';
        solution[2][5] = '|';
        for (int i = 0; i < 14; i++) {
            solution[2][i] = '-';
        }
        solution[2][4] = '*';
        for (int i = 3; i < 20; i++) {
            solution[i][3] = '|';
        }
        for (int i = 4; i < 15; i++) {
            solution[3][i] = '*';
        }
        solution[2][14] = '|';
        solution[1][14] = '|';
        solution[0][14] = '-';
        solution[0][15] = '-';
        solution[0][16] = '-';
        for (int i = 1; i < 7; i++) {
            solution[i][16] = '|';
        }
        solution[7][14] = '-';
        solution[7][15] = '-';
        solution[7][16] = '-';
        for (int i = 5; i < 15; i++) {
            solution[4][i] = '-';
        }
        solution[5][14] = '|';
        solution[6][14] = '|';
        for (int i = 1; i < 7; i++) {
            solution[i][15] = '*';
        }
        for (int i = 5; i < 20; i++) {
            solution[i][5] = '|';
        }
        for (int i = 5; i < 17; i++) {
            solution[12][i] = '-';
            solution[13][i] = '*';
            solution[14][i] = '-';
        }
        solution[11][16] = '|';
        solution[10][16] = '|';
        solution[14][18] = '|';
        solution[13][18] = '|';
        solution[12][18] = '|';
        solution[11][18] = '-';
        solution[11][19] = '-';
        solution[9][16] = '-';
        solution[9][17] = '-';
        solution[9][18] = '-';
        solution[9][19] = '-';
        solution[14][17] = '-';
        for (int i = 10; i < 14; i++) {
            solution[i][17] = '*';
        }
        solution[10][18] = '*';
        solution[10][19] = '*';
        for(int i = 5; i < 13; i++) {
            solution[8][i] = '-';
            solution[10][i] = '-';
            solution[9][i] = '*';
        }
        for (int i = 8; i < 11; i++) {
            solution[i][13] = '|';
        }
        for(int i = 5; i < 19; i++) {
            solution[17][i] = '-';
            solution[19][i] = '-';
            solution[18][i] = '*';
        }
        for (int i = 17; i < 20; i++) {
            solution[i][19] = '|';
        }
        for(int i = 3; i >= 0; i--) {
            solution[14][i] = '-';
            solution[16][i] = '-';
            solution[15][i] = '*';
        }
        for (int i = 14; i < 17; i++) {
            solution[i][0] = '|';
        }
        addPits();
        //printMap(solution);
    }
    private void addPits(){
        solution[1][2] = '0';
        solution[3][7] = '0';
        solution[3][12] = '0';
        solution[6][4] = '0';
        solution[15][4] = '0';
        solution[9][10] = '0';
        //solution[13][17] = '0';
        solution[13][15] = '0';
        solution[18][10] = '0';
    }

    /**
     * Determines if the user reached the end of the maze.
     * @return true if the user is at the end, false otherwise.
     */
    // [쉬움] 직관적인 짧은 미로 맵
    private void fillEasySolution() {
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) solution[i][j] = '-';
        }
        for (int j = 0; j <= 10; j++) solution[1][j] = '*';
        for (int i = 1; i <= 10; i++) solution[i][10] = '*';
        for (int j = 10; j < 20; j++) solution[10][j] = '*';
        solution[1][7] = '0';
        solution[10][15] = '0';
    }

    // [어려움] 꺾임과 함정이 많은 지그재그 미로 맵
    private void fillHardSolution() {
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) solution[i][j] = '-';
        }
        for (int j = 0; j <= 4; j++) solution[1][j] = '*';
        for (int i = 1; i <= 15; i++) solution[i][4] = '*';
        for (int j = 4; j <= 12; j++) solution[15][j] = '*';
        for (int i = 3; i <= 15; i++) solution[i][12] = '*';
        for (int j = 12; j <= 17; j++) solution[3][j] = '*';
        for (int i = 3; i <= 10; i++) solution[i][17] = '*';
        for (int j = 17; j < 20; j++) solution[10][j] = '*';
        for (int j = 5; j <= 9; j++) solution[6][j] = '*';
        for (int j = 13; j <= 16; j++) solution[12][j] = '*';
        solution[4][4] = '0';
        solution[10][4] = '0';
        solution[15][8] = '0';
        solution[3][15] = '0';
    }
    // 웹 화면(index.html)에 현재 미로 지도와 상태를 전달하는 함수
    public String getWebMapString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                if (fogMode && (Math.abs(row - i) > visionRadius || Math.abs(col - j) > visionRadius)) {
                    sb.append('?');
                } else {
                    sb.append(myMap[i][j]);
                }
            }
            if (i < 19) sb.append("\\n");
        }
        return sb.toString();
    }

    public boolean getHasTorch() { return hasTorch; }
    public boolean getHasKey() { return hasKey; }
    public boolean getRawWin() { return (row == 10 && col == 19 && hasKey); }
    public boolean moveMonsterAndCheckHit() {
        if (row == monRow && col == monCol) return true;
        int nextCol = monCol + monDir;
        if (nextCol >= 0 && nextCol < 20 && solution[monRow][nextCol] == '*') {
            monCol = nextCol;
        } else {
            monDir = -monDir;
            if (monCol + monDir >= 0 && monCol + monDir < 20 && solution[monRow][monCol + monDir] == '*') {
                monCol += monDir;
            }
        }
        return (row == monRow && col == monCol);
    }

    public int getMonRow() { return monRow; }
    public int getMonCol() { return monCol; }
    public boolean didIWin() {
        if (row == 10 && col == 19) {
            if (hasKey) {
                return true;
            } else {
                System.out.println("🔒 출구가 잠겨 있습니다! 먼저 열쇠(K)를 찾아오세요!");
                return false;
            }
        }
        return false;
    
    }
}
