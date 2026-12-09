# 🏰 Maze Runner 2D (Java 오픈소스 개선 프로젝트)

기존 콘솔 텍스트 기반의 Java 미로 탈출 게임([robertyoung2/Maze-Runner](https://github.com/robertyoung2/Maze-Runner))을 분석하여, 논리 버그를 수정하고 체력·안개·아이템·난이도·하이스코어·실시간 몬스터와 **Java Swing 기반 2D 그래픽 UI(`MazeGUI`)**를 추가한 개선 프로젝트입니다.

---

## 📌 참고 원본 오픈소스
* **원본 저장소:** [https://github.com/robertyoung2/Maze-Runner](https://github.com/robertyoung2/Maze-Runner)
* **개발 및 테스트 환경:** Java (JDK 21 / Eclipse IDE), Ubuntu Linux (GitHub Codespaces)

---

## ✨ 주요 개선 사항

### 1. 기존 로직 버그 수정 (`MazeRunner.java`, `Maze.java`)
* **벽 충돌 시 이동 횟수 차감 버그 수정 (`userMove`):** 이동 가능 여부 검사 전 무조건 `moves_taken++`가 실행되던 문제를, 실제 이동 성공 시에만 증가하도록 교정
* **최대 이동 횟수 경계값 수정 (`main`, `movesMessage`):** `<= 100` 고정 조건으로 난이도별 이동 횟수(120/100/80회)가 정상 적용되지 않던 문제를 `maxMoves` 기준으로 교정
* **배열 인덱스 경계값 오류 수정 (`Maze.java`):** `isThereAPit`, `canMove`의 경계 검사(`> 20`)를 `>= 20`으로 수정하여 출구(19열) 도착 시 발생하던 `ArrayIndexOutOfBoundsException` 해결
* **보통 난이도 진행 불가 함정 수정 (`addPits`):** 벽 바로 앞 `(13, 17)` 위치에 배치되어 점프가 불가능하던 함정을 제거하여 정상 클리어 가능하도록 보완

### 2. 게임성 및 사용성(UX) 확장 (`Maze.java`, `MazeRunner.java`)
* **체력(`HP ♥♥♥`) 시스템:** 벽에 3회 연속 충돌하거나 몬스터와 부딪히면 체력이 1칸 감소하며, 0이 되면 게임 오버
* **동적 시야 제한(안개) & 아이템:** 내 주변만 보이는 안개 모드(`?`)와 시야를 넓혀주는 **횃불(`T`)**, 출구 잠금을 해제하는 **열쇠(`K`)** 추가
* **난이도 선택 및 멀티 미로 맵 (`Maze(level)`):** 쉬움(안개X, 갈림길 포함 입문용 맵, 120회) / 보통(원본 맵 + 5×5 안개, 100회) / 어려움(지그재그 맵 + 3×3 안개, 80회) 3가지 난이도 구현
* **클리어 시간 측정 및 하이스코어 랭킹 (`saveAndShowRanking`):** 탈출 소요 시간(초)을 측정하고 `ranking.txt` 파일에 저장해 이동 횟수 기준 **TOP 5 명예의 전당** 출력 (콘솔·2D 버전 랭킹 파일 연동)
* **함정(`0`) 회피 및 조작 개선:** 함정 앞 `n` 선택 시 즉시 사망 대신 우회 허용, `WASD` 통일 및 한국어 안내

### 3. Java Swing 2D 그래픽 인터페이스 & 실시간 몬스터 (`MazeGUI.java`)
* 기존 텍스트 콘솔 출력의 가독성 한계와 매 턴 `Enter`를 쳐야 하는 답답함을 해결하기 위해 **`Maze.java` 핵심 로직은 유지한 채 2D GUI를 별도 계층으로 확장**
* 상단 상태 HUD(체력 하트·남은 기회·**실시간 경과 시간**·아이템 보유 현황), 20×20 컬러 타일, 방향키/`WASD` 실시간 입력, 이동 횟수 단계별 경고(50/75/90회) 및 함정·승리 팝업 구현
* **실시간 순찰 몬스터(`M`) 추가:** `javax.swing.Timer`를 활용해 1.5초마다 복도를 왕복 순찰하는 보라색 몬스터(`M`)를 구현해, 충돌 시 체력이 1칸 감소하도록 긴장감을 높임
* **2D 랭킹 팝업 및 다시 시작 기능:** 탈출 시 닉네임을 입력받아 `ranking.txt`에 기록을 저장하고 **TOP 5 명예의 전당 팝업**을 표시하며, 게임 종료 후 **다시 도전(`예/아니오`)** 팝업으로 재시작 가능

---

## 🎮 실행 방법 및 조작법

### 1) 2D 그래픽 버전
```bash
javac Maze.java MazeGUI.java
java MazeGUI
```
*(Eclipse 등 IDE에서 `MazeGUI.java` 실행 시 난이도 선택 팝업과 함께 2D 게임 창이 열립니다.)*

### 2) 콘솔 버전 (Eclipse Console / Ubuntu Linux)
```bash
javac Maze.java MazeRunner.java
java MazeRunner
```

### 조작키 & 2D 화면 기호
* **이동:** 방향키 (`↑` `↓` `←` `→`) 또는 `W` `A` `S` `D`
* **기호:** `파란 네모(벽)` / `초록 원(플레이어)` / `보라색 원(몬스터 M)` / `빨간 네모(함정)` / `주황 네모(횃불 T)` / `노란 네모(열쇠 K)` / `어두운 남색(안개)`
