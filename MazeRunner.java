// MazeRunner game designed using the Rubic from the Microsoft course DEV276x, Final Project Complete.

import java.util.*;
import java.util.*;
import java.io.*;    
public class MazeRunner {

    public static Maze myMap = new Maze();
    public static int moves_taken = 0;
    public static int hp = 3;         // 시작 체력 (하트 3개)
    public static int wall_hits = 0;  // 벽에 부딪힌 횟수 세기
    public static Scanner input = new Scanner(System.in);
    public static int maxMoves = 100;
    
    public static void main(String[] args) {
        intro();
        long startTime = System.currentTimeMillis();   // ✅ 게임 시작 시간 기록!

        while (!myMap.didIWin() && moves_taken < maxMoves && hp > 0) {
            String direction = userMove();
            movesMessage(moves_taken);
            navigatePit(direction);
        }
        if (myMap.didIWin()) {
            long endTime = System.currentTimeMillis(); // ✅ 끝난 시간 기록!
            double seconds = (endTime - startTime) / 1000.0;
            System.out.printf("축하합니다! 총 %d번 이동, %.1f초 만에 탈출했습니다!\n", moves_taken, seconds);
            saveAndShowRanking(moves_taken, seconds);  // ✅ 랭킹 저장 및 출력!
        } else if (hp <= 0) {
            System.out.println("체력이 모두 떨어졌습니다! 게임 오버!");
        }
    }

    // method to introduce player to the game and show starting position
   public static void intro() {
        System.out.println("=== 미로 탈출 게임 (Maze Runner) ===");
        System.out.println("난이도를 선택하세요:");
        System.out.println("1. 쉬움 (안개 없음, 기회 120회)");
        System.out.println("2. 보통 (5x5 안개, 기회 100회)");
        System.out.println("3. 어려움 (3x3 좁은 안개, 기회 80회)");
        System.out.print("번호 입력 (1~3): ");
        String choice = input.next();

        if (choice.equals("1")) {
            myMap = new Maze(1);
            maxMoves = 120;
        } else if (choice.equals("3")) {
            myMap = new Maze(3);
            maxMoves = 80;
        } else {
            myMap = new Maze(2);
            maxMoves = 100;
        }
        System.out.println("게임을 시작합니다! (남은 기회: " + maxMoves + "회)");
        myMap.printMap();
    }

    // method to get user input for move, and to check if move is valid
    public static String userMove() {
        Scanner input = new Scanner(System.in);

        System.out.print("어디로 이동할까요? (W:위, S:아래, A:왼쪽, D:오른쪽): ");
String user_direction = input.next();

while (!user_direction.matches("[wasdWASD]")) {
    System.out.println("잘못된 입력입니다. W, A, S, D 중 하나를 입력하세요.");
    user_direction = input.next();
}

String direction = user_direction.toUpperCase();
// W, A, S, D를 기존 Maze가 알아듣는 U, D, L, R로 바꿔줍니다
if (direction.equals("W")) direction = "U";
else if (direction.equals("S")) direction = "D";
else if (direction.equals("A")) direction = "L";
else if (direction.equals("D")) direction = "R";
        

        if (myMap.canIMoveRight() && direction.equals("R")) {
            myMap.moveRight();
            moves_taken++;
        } else if (myMap.canIMoveLeft() && direction.equals("L")) {
            myMap.moveLeft();
            moves_taken++;
        } else if (myMap.canIMoveUp() && direction.equals("U")) {
            myMap.moveUp();
            moves_taken++;
        } else if (myMap.canIMoveDown() && direction.equals("D")) {
            myMap.moveDown();
            moves_taken++;
        } else {
            wall_hits++;
            System.out.println("벽에 부딪혔습니다! (" + wall_hits + "/3회 경고)");
            if (wall_hits == 3) {
                hp--;
                wall_hits = 0;
                System.out.println("[피해!] 벽에 3번 부딪혀 체력이 1 깎였습니다!");
            }
        }
        myMap.printMap();

        return direction;
    }

    // method to provide warnings at certain move count remaining
    public static void movesMessage(int moves) {
        System.out.print("현재 이동: " + moves + "회 | 남은 기회: " + (maxMoves - moves) + "회 | ");
        printHp();
    if (moves == 50) {
        System.out.println("[주의] 50번 이동했습니다! 절반 남았습니다.");
    } else if (moves == 75) {
        System.out.println("[경고] 75번 이동했습니다! 이제 25번 남았습니다.");
    } else if (moves == 90) {
        System.out.println("[위험] 90번 이동했습니다! 10번밖에 안 남았습니다!");
  } else if (moves >= maxMoves && !myMap.didIWin()) {
        System.out.println("이동 횟수(" + maxMoves + "회)를 모두 써서 출구가 닫혔습니다. 게임 오버!");
        System.exit(0);
    }
}

    // method to navigate pits in maze
   public static void navigatePit(String direction) {
        Scanner input = new Scanner(System.in);
        if (myMap.isThereAPit(direction)) {
            System.out.print("주의! 앞에 함정(0)이 있습니다. 뛰어넘을까요? (y/n): ");
            String decision = input.next();
            if (decision.charAt(0) == 'y' || decision.charAt(0) == 'Y') {
                myMap.jumpOverPit(direction);
                myMap.printMap();   //  뛰어넘은 뒤 현재 위치 지도 다시 보여주기
            } else {
                
                System.out.println("함정을 피해 제자리에 멈췄습니다. 다른 방향을 선택하세요!");
            }
        }
    }
    public static void printHp() {
        System.out.print("체력: ");
        for (int i = 0; i < 3; i++) {
            if (i < hp) {
                System.out.print("♥ ");
            } else {
                System.out.print("♡ ");
            }
        }
        System.out.println();
    }
    // 기록을 ranking.txt에 저장하고 이동 횟수 적은 순으로 TOP 5를 보여주는 함수
    public static void saveAndShowRanking(int moves, double seconds) {
        System.out.print("랭킹에 등록할 닉네임을 입력하세요: ");
        String name = input.next();

        // 1. 파일에 내 기록 한 줄 추가하기 (닉네임,이동횟수,시간)
        try {
            FileWriter fw = new FileWriter("ranking.txt", true);
            fw.write(name + "," + moves + "," + String.format("%.1f", seconds) + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("랭킹 저장 중 오류가 발생했습니다.");
        }

        // 2. 파일에서 모든 기록 읽어와 이동 횟수 순으로 정렬하기
        ArrayList<String[]> records = new ArrayList<>();
        try {
            File file = new File("ranking.txt");
            Scanner fileScanner = new Scanner(file);
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (!line.isEmpty()) {
                    records.add(line.split(","));
                }
            }
            fileScanner.close();
        } catch (Exception e) {
            System.out.println("랭킹을 불러오는 중 오류가 발생했습니다.");
        }

        // 이동 횟수(1번 칸)가 적은 순서대로 정렬
        records.sort((a, b) -> Integer.compare(Integer.parseInt(a[1]), Integer.parseInt(b[1])));

        // 3. TOP 5 출력하기
        System.out.println("\n===== 명예의 전당 (TOP 5) =====");
        int limit = Math.min(5, records.size());
        for (int i = 0; i < limit; i++) {
            String[] r = records.get(i);
            System.out.println((i + 1) + "위 | " + r[0] + " | " + r[1] + "회 이동 | " + r[2] + "초");
        }
        System.out.println("==================================");
    }
}
