package asteroids;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.JFrame;

import animation.AbstractAnimation;

/**
 * Mohamed Farah Mohamed, Josh Tsen
 * December 1, 2026
 *
 * The main Asteroids game. It runs the game loop, keeps track of the
 * ship, asteroids and bullets, and draws everything on the screen.
 */
public class AsteroidsGame extends AbstractAnimation implements KeyListener {
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 600;
    private static final int NUM_ASTEROIDS = 5;
    private static final double MAX_ASTEROID_SPEED = 2;
    private static final double SAFE_SPAWN_DISTANCE = 120;

    private Ship ship;
    private List<Asteroid> asteroids = new CopyOnWriteArrayList<>();
    private List<Bullet> bullets = new CopyOnWriteArrayList<>();
    private int score = 0;
    private int wave = 1;
    private boolean leftHeld;
    private boolean rightHeld;
    private boolean thrustHeld;
    private boolean shootRequested;
    private boolean hyperspaceRequested;
    private Random random = new Random();

    public AsteroidsGame() {
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        ship = new Ship(this, WINDOW_WIDTH / 2.0, WINDOW_HEIGHT / 2.0);
        createAsteroids(NUM_ASTEROIDS);
    }

    private void createAsteroids(int count) {
        for (int i = 0; i < count; i++) {
            double x;
            double y;
            do {
                x = random.nextDouble() * WINDOW_WIDTH;
                y = random.nextDouble() * WINDOW_HEIGHT;
            } while (Math.hypot(x - ship.getX(), y - ship.getY()) < SAFE_SPAWN_DISTANCE);
            double dx = randomSpeed();
            double dy = randomSpeed();
            asteroids.add(new Asteroid(this, x, y, dx, dy));
        }
    }

    private double randomSpeed() {
        return (random.nextDouble() * 2 - 1) * MAX_ASTEROID_SPEED;
    }

    @Override
    protected void nextFrame() {
        if (ship.isAlive()) {
            handleInput();
            ship.nextFrame();
        }

        for (Asteroid asteroid : asteroids) {
            asteroid.nextFrame();
        }
        for (Bullet bullet : bullets) {
            bullet.nextFrame();
        }

        checkCollisions();

        asteroids.removeIf(asteroid -> !asteroid.isAlive());
        bullets.removeIf(bullet -> !bullet.isAlive());

        if (asteroids.isEmpty() && ship.isAlive()) {
            wave++;
            createAsteroids(NUM_ASTEROIDS + wave - 1);
        }
    }

    private void handleInput() {
        if (leftHeld) {
            ship.rotate(-1);
        }
        if (rightHeld) {
            ship.rotate(1);
        }
        if (thrustHeld) {
            ship.thrust();
        }
        if (shootRequested) {
            bullets.add(ship.shoot());
            shootRequested = false;
        }
        if (hyperspaceRequested) {
            ship.hyperspace();
            hyperspaceRequested = false;
        }
    }

    private void checkCollisions() {
        for (Asteroid asteroid : asteroids) {
            for (Bullet bullet : bullets) {
                if (bullet.isAlive() && asteroid.isAlive()
                        && bullet.collidesWith(asteroid)) {
                    bullet.destroy();
                    asteroid.destroy();
                    score += asteroid.getPoints();
                }
            }

            if (ship.isAlive() && asteroid.isAlive()
                    && ship.collidesWith(asteroid)) {
                ship.destroy();
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        for (Asteroid asteroid : asteroids) {
            asteroid.paint(g2);
        }
        for (Bullet bullet : bullets) {
            bullet.paint(g2);
        }
        if (ship.isAlive()) {
            ship.paint(g2);
        }

        g2.setColor(Color.WHITE);
        if (ship.isAlive()) {
            g2.drawString("Score: " + score + "   Wave: " + wave, 10, 20);
        } else {
            drawCentered(g2, "GAME OVER", WINDOW_HEIGHT / 2 - 10);
            drawCentered(g2, "Score: " + score, WINDOW_HEIGHT / 2 + 10);
        }
    }

    private void drawCentered(Graphics2D g2, String text, int y) {
        int width = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, (WINDOW_WIDTH - width) / 2, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                leftHeld = true;
                break;
            case KeyEvent.VK_RIGHT:
                rightHeld = true;
                break;
            case KeyEvent.VK_UP:
                thrustHeld = true;
                break;
            case KeyEvent.VK_SPACE:
                shootRequested = true;
                break;
            case KeyEvent.VK_DOWN:
                hyperspaceRequested = true;
                break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                leftHeld = false;
                break;
            case KeyEvent.VK_RIGHT:
                rightHeld = false;
                break;
            case KeyEvent.VK_UP:
                thrustHeld = false;
                break;
            default:
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Asteroids - Team Power");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        AsteroidsGame game = new AsteroidsGame();
        Container contentPane = frame.getContentPane();
        contentPane.add(game, BorderLayout.CENTER);

        frame.pack();
        frame.setResizable(false);
        frame.setVisible(true);

        game.requestFocusInWindow();
        game.start();
    }
}