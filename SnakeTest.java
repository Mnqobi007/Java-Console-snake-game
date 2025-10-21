import java.awt.Point;
import java.util.Random;
import java.util.Scanner;

public class SnakeTest {

    private static final int GRID_SIZE = 10;
    private MyArrayListHM<Point> snake;
    private Point food;
    private Random rand;
    private Scanner scanner;
    private char direction; // 'W' 'A' 'S' 'D'

    public SnakeTest() {
        rand = new Random();
        scanner = new Scanner(System.in);
    }

    private void startGame() {
        snake = new MyArrayListHM<>();
        // start in center
        int cx = GRID_SIZE / 2;
        int cy = GRID_SIZE / 2;
        snake.add(snake.getSize(), new Point(cx, cy)); // length 1
        placeFood();
        direction = 'D'; // default direction right
    }

    private void placeFood() {
        while (true) {
            int fx = rand.nextInt(GRID_SIZE);
            int fy = rand.nextInt(GRID_SIZE);
            Point p = new Point(fx, fy);
            if (!snake.contains(p)) {
                food = p;
                return;
            }
        }
    }

    private void displayGrid(int score) {
        for (int y = 0; y < GRID_SIZE; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < GRID_SIZE; x++) {
                Point cur = new Point(x, y);
                if (food.equals(cur)) {
                    row.append("* ");
                } else {
                    boolean isPart = false;
                    for (int i = 0; i < snake.getSize(); i++) {
                        Point seg = snake.get(i);
                        if (seg.equals(cur)) {
                            if (i == 0) { // head stored at index 0
                                row.append("H ");
                            } else {
                                row.append("b ");
                            }
                            isPart = true;
                            break;
                        }
                    }
                    if (!isPart) row.append(". ");
                }
            }
            System.out.println(row.toString().trim());
        }
        System.out.println("Score: " + score);
    }

    private char readDirection(char currentDir) {
        System.out.print("Enter direction (WASD) or press Enter to keep [" + currentDir + "]: ");
        String line = scanner.nextLine().trim().toUpperCase();
        if (line.isEmpty()) return currentDir;
        char c = line.charAt(0);
        if (c != 'W' && c != 'A' && c != 'S' && c != 'D') {
            System.out.println("Invalid input. Keeping previous direction: " + currentDir);
            return currentDir;
        }
        if ((currentDir == 'W' && c == 'S') || (currentDir == 'S' && c == 'W') ||
            (currentDir == 'A' && c == 'D') || (currentDir == 'D' && c == 'A')) {
            System.out.println("Can't reverse direction directly. Keeping previous direction: " + currentDir);
            return currentDir;
        }
        return c;
    }

    private boolean moveSnake(boolean[] ateFoodFlag) {
        Point head = snake.get(0);
        int hx = head.x;
        int hy = head.y;
        int nx = hx, ny = hy;
        switch (direction) {
            case 'W': ny = hy - 1; break;
            case 'S': ny = hy + 1; break;
            case 'A': nx = hx - 1; break;
            case 'D': nx = hx + 1; break;
        }
        nx = (nx + GRID_SIZE) % GRID_SIZE;
        ny = (ny + GRID_SIZE) % GRID_SIZE;
        Point newHead = new Point(nx, ny);

        Point tail = snake.get(snake.getSize() - 1);

        if (snake.contains(newHead)) {
            boolean isTail = newHead.equals(tail);
            if (!isTail) return false;
        }

        if (newHead.equals(food)) {
            snake.add(0, newHead);
            ateFoodFlag[0] = true;
        } else {
            ateFoodFlag[0] = false;
            snake.add(0, newHead);
            snake.remove(snake.getSize() - 1);
        }
        return true;
    }

    public void run() {
        boolean playAgain = true;
        while (playAgain) {
            startGame();
            int score = 0;
            boolean alive = true;
            while (alive) {
                displayGrid(score);
                direction = readDirection(direction);
                boolean[] ate = new boolean[1];
                alive = moveSnake(ate);
                if (!alive) break;
                if (ate[0]) {
                    score++;
                    placeFood();
                }
            }
            System.out.println("Game Over! Final Length: " + snake.getSize() + ", Score: " + score);
            System.out.print("Play again? (Y/N): ");
            String ans = scanner.nextLine().trim().toUpperCase();
            playAgain = ans.startsWith("Y");
        }
        System.out.println("Thanks for playing!");
    }

    public static void main(String[] args) {
        SnakeTest game = new SnakeTest();
        game.run();
    }
}
