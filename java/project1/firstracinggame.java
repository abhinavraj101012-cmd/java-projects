package project1;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class firstracinggame extends JPanel implements ActionListener {

    int playerX = 175;
    int playerY = 500;

    int score = 0;
    int speed = 5;
    boolean gameOver = false;

    Timer timer;
    Random random = new Random();

    ArrayList<Rectangle> enemies = new ArrayList<>();

    int roadLineY = 0;

    // Constructor
    public firstracinggame() {

        setPreferredSize(new Dimension(400, 600));
        setBackground(Color.GREEN);

        timer = new Timer(16, this);
        timer.start();

        // Keyboard controls
        addKeyListener(new KeyAdapter() {

            public void keyPressed(KeyEvent e) {

                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    playerX -= 25;
                }

                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    playerX += 25;
                }

                if (e.getKeyCode() == KeyEvent.VK_ENTER && gameOver) {
                    restartGame();
                }

                // Keep car inside road
                playerX = Math.max(60, Math.min(300, playerX));
            }
        });

        setFocusable(true);
    }

    // Draw everything
    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Grass
        g.setColor(new Color(30, 130, 30));
        g.fillRect(0, 0, 400, 600);

        // Road
        g.setColor(Color.DARK_GRAY);
        g.fillRect(50, 0, 300, 600);

        // Road borders
        g.setColor(Color.WHITE);
        g.fillRect(50, 0, 5, 600);
        g.fillRect(345, 0, 5, 600);

        // Moving road lines
        g.setColor(Color.YELLOW);

        for (int i = 0; i < 8; i++) {
            g.fillRect(195, (i * 100 + roadLineY) % 600, 10, 50);
        }

        // Player car
        drawCar(g, playerX, playerY, Color.RED);

        // Enemy cars
        for (Rectangle enemy : enemies) {
            drawCar(g, enemy.x, enemy.y, Color.BLUE);
        }

        // Score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 30);

        // Game Over screen
        if (gameOver) {

            g.setColor(Color.BLACK);
            g.fillRect(50, 220, 300, 150);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("GAME OVER", 105, 270);

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.drawString("Final Score: " + score, 140, 310);
            g.drawString("Press ENTER to Restart", 90, 345);
        }
    }

    // Draw a car
    public void drawCar(Graphics g, int x, int y, Color color) {

        g.setColor(color);
        g.fillRoundRect(x, y, 40, 70, 10, 10);

        // Windows
        g.setColor(Color.CYAN);
        g.fillRect(x + 7, y + 12, 26, 15);

        // Wheels
        g.setColor(Color.BLACK);
        g.fillRect(x - 4, y + 10, 5, 15);
        g.fillRect(x + 39, y + 10, 5, 15);
        g.fillRect(x - 4, y + 45, 5, 15);
        g.fillRect(x + 39, y + 45, 5, 15);
    }

    // Game loop
    @Override
    public void actionPerformed(ActionEvent e) {

        if (gameOver) {
            repaint();
            return;
        }

        // Move road
        roadLineY += speed;

        if (roadLineY >= 100) {
            roadLineY = 0;
        }

        // Create enemy cars
        if (random.nextInt(40) == 0) {

            int enemyX = 80 + random.nextInt(3) * 100;

            enemies.add(new Rectangle(enemyX, -70, 40, 70));
        }

        // Move enemy cars
        for (int i = 0; i < enemies.size(); i++) {

            Rectangle enemy = enemies.get(i);

            enemy.y += speed;

            // Collision detection
            Rectangle player = new Rectangle(playerX, playerY, 40, 70);

            if (player.intersects(enemy)) {
                gameOver = true;
            }

            // Increase score
            if (enemy.y > 600) {
                enemies.remove(i);
                score += 10;
                i--;
            }
        }

        // Increase difficulty
        speed = 5 + score / 100;

        repaint();
    }

    // Restart game
    public void restartGame() {

        playerX = 175;
        score = 0;
        speed = 5;
        gameOver = false;

        enemies.clear();

        repaint();
    }

    // Main method
    public static void main(String[] args) {

        JFrame frame = new JFrame("Java Racing Game");

        firstracinggame game = new firstracinggame();

        frame.add(game);

        frame.pack();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setLocationRelativeTo(null);

        frame.setResizable(false);

        frame.setVisible(true);

        game.requestFocusInWindow();
    }
}