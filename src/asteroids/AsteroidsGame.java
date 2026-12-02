package asteroids;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JFrame;

import animation.AbstractAnimation;

/**
 * Mohamed Farah Mohamed
 * December 1, 2026
 *
 * The main Asteroids game. It runs the game loop, keeps track of the
 * asteroids and bullets, and draws everything on the screen.
 */
public class AsteroidsGame extends AbstractAnimation implements KeyListener {
    // Width and height of the game window, in pixels
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 600;

    // Number of asteroids at the start of the game
    private static final int NUM_ASTEROIDS = 5;

    // Fastest an asteroid can move in each direction, in pixels per frame
    private static final double MAX_ASTEROID_SPEED = 2;

    // All the asteroids still in the game
    private List<Asteroid> asteroids = new ArrayList<>();

    // All the bullets still flying
    private List<Bullet> bullets = new ArrayList<>();

    // Used to give asteroids random starting places and speeds
    private Random random = new Random();

    /**
     * Creates the game, lets it receive key presses, and adds the
     * starting asteroids.
     */
    public AsteroidsGame() {
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setFocusable(true);
        addKeyListener(this);
        createAsteroids();
    }

    /**
     * Adds the starting asteroids at random places with random speeds.
     */
    private void createAsteroids() {
        for (int i = 0; i < NUM_ASTEROIDS; i++) {
            double x = random.nextDouble() * WINDOW_WIDTH;
            double y = random.nextDouble() * WINDOW_HEIGHT;
            double dx = randomSpeed();
            double dy = randomSpeed();
            asteroids.add(new Asteroid(this, x, y, dx, dy));
        }
    }

    /**
     * Returns a random speed between -MAX_ASTEROID_SPEED and
     * MAX_ASTEROID_SPEED.
     *
     * @return the random speed
     */
    private double randomSpeed() {
        return (random.nextDouble() * 2 - 1) * MAX_ASTEROID_SPEED;
    }

    /**
     * Updates the game for the next frame.
     */
    @Override
    protected void nextFrame() {
    }

    /**
     * Draws the game.
     *
     * @param g the graphics context to draw on
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
    }

    /**
     * Called when a key is pressed.
     *
     * @param e information about the key
     */
    @Override
    public void keyPressed(KeyEvent e) {
        // To be added: rotate, thrust, shoot, hyperspace
    }

    /**
     * Called when a key is released.
     *
     * @param e information about the key
     */
    @Override
    public void keyReleased(KeyEvent e) {
        // To be added: stop rotating or thrusting
    }
    
    @Override
public void keyTyped(KeyEvent e) {
    // Not used
}
        /**
     * Opens the game window and starts the game.
     *
     * @param args not used
     */
    public static void main(String[] args) {
               // Create the game window and end the program when it is closed
        JFrame frame = new JFrame("Asteroids - Team Power");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create the game and put it in the center of the window
        AsteroidsGame game = new AsteroidsGame();
        Container contentPane = frame.getContentPane();
        contentPane.add(game, BorderLayout.CENTER);

        // Size the window to fit the game and show it
        frame.pack();
        frame.setResizable(false);
        frame.setVisible(true);

        // Give the game the keyboard and start the game loop
        game.requestFocusInWindow();
        game.start();
    }

}