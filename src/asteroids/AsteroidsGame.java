package asteroids;

import animation.AbstractAnimation;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JButton;
import javax.swing.JFrame;

/**
 * Mohamed Farah Mohamed, Josh Tsen
 * December 1, 2026
 *
 * The main Asteroids game. It runs the game loop, keeps track of the
 * ship, asteroids and bullets, and draws everything on the screen.
 */
public class AsteroidsGame extends AbstractAnimation implements KeyListener {
    // Width and height of the game window, in pixels
    private static final int WINDOW_WIDTH = 600;
    private static final int WINDOW_HEIGHT = 600;

    // Number of asteroids in the first wave
    private static final int NUM_ASTEROIDS = 5;

    // Fastest an asteroid can move in the first wave, in pixels per frame
    private static final double MAX_ASTEROID_SPEED = 2;

    // How much faster asteroids get each new wave, in pixels per frame
    private static final double SPEED_INCREASE_PER_WAVE = 0.5;

    // New asteroids appear at least this far from the ship, in pixels
    private static final double SAFE_SPAWN_DISTANCE = 120;

    // Where the score text is drawn, in pixels from the top-left corner
    private static final int SCORE_X = 10;
    private static final int SCORE_Y = 20;

    // Space above and below the center for the game over text
    private static final int TEXT_GAP = 10;

    // Space between the title and the Play button, in pixels
    private static final int TITLE_GAP = 60;

    // Sound played when the ship shoots
    private static final String SHOOT_SOUND = "sounds/shoot.wav";

    // Sound played when a bullet destroys an asteroid
    private static final String EXPLOSION_SOUND = "sounds/explosion.wav";

    // File where the best score is saved
    private static final String HIGH_SCORE_FILE = "highscore.txt";

    // The player's ship
    private Ship ship;

    // All the asteroids still in the game. This list is safe to change
    // while the screen is being drawn.
    private List<Asteroid> asteroids = new CopyOnWriteArrayList<>();

    // All the bullets still flying
    private List<Bullet> bullets = new CopyOnWriteArrayList<>();

    // Points earned so far
    private int score = 0;

    // The current wave. Each new wave has more and faster asteroids.
    private int wave = 1;

    // Saves and loads the best score
    private HighScoreFile highScoreFile = new HighScoreFile(HIGH_SCORE_FILE);

    // The best score ever, loaded from the file
    private int highScore;

    // True while the left, right or up arrow key is held down
    private boolean leftHeld;
    private boolean rightHeld;
    private boolean thrustHeld;

    // True when the player asked to shoot or jump. Cleared once it happens.
    private boolean shootRequested;
    private boolean hyperspaceRequested;

    // Gives asteroids random starting places and speeds
    private Random random = new Random();

    // False until the player clicks Play
    private boolean started = false;

    // True while the "Quit game? Y/N" question is on the screen
    private boolean askingToQuit = false;

    // The button on the start screen
    private JButton playButton = new JButton("Play");

    /**
     * Creates the game. Sets the window size, lets the game receive
     * key presses, places the ship in the center, and adds the
     * starting asteroids.
     */
    public AsteroidsGame() {
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        // The ship must exist first, so asteroids can stay away from it
        ship = new Ship(this, WINDOW_WIDTH / 2.0, WINDOW_HEIGHT / 2.0);
        createAsteroids(NUM_ASTEROIDS);

        // Load the best score saved from earlier games
        highScore = highScoreFile.load();

        // Show the Play button in the center of the start screen
        setLayout(new GridBagLayout());
        playButton.addActionListener(event -> startGame());
        add(playButton);
    }

    /**
     * Starts the game when the Play button is clicked. Removes the
     * button and gives the keyboard back to the game.
     */
    private void startGame() {
        started = true;
        remove(playButton);
        revalidate();
        requestFocusInWindow();
    }

    /**
     * Adds asteroids at random places with random speeds. Each
     * asteroid is placed at least SAFE_SPAWN_DISTANCE away from the
     * ship, so the player is not hit right away.
     *
     * @param count the number of asteroids to add
     */
    private void createAsteroids(int count) {
        for (int i = 0; i < count; i++) {
            double x;
            double y;

            // Pick a random spot, and pick again if it is too close to the ship
            do {
                x = random.nextDouble() * WINDOW_WIDTH;
                y = random.nextDouble() * WINDOW_HEIGHT;
            } while (Math.hypot(x - ship.getX(), y - ship.getY())
                    < SAFE_SPAWN_DISTANCE);

            // Give the asteroid a random speed in each direction
            double dx = randomSpeed();
            double dy = randomSpeed();
            asteroids.add(new Asteroid(this, x, y, dx, dy));
        }
    }

    /**
     * Returns a random speed for an asteroid. The top speed goes up
     * each wave, so later waves are harder.
     *
     * @return the random speed
     */
    private double randomSpeed() {
        double maxSpeed = MAX_ASTEROID_SPEED
                + (wave - 1) * SPEED_INCREASE_PER_WAVE;

        // nextDouble() is 0 to 1, so this gives -1 to 1, then scales it
        return (random.nextDouble() * 2 - 1) * maxSpeed;
    }

    /**
     * Updates the game for one frame. Handles the keys, moves every
     * object, checks for hits, removes destroyed objects, and starts a
     * new wave when all asteroids are gone.
     */
    @Override
    protected void nextFrame() {
        // Wait on the start screen, and freeze while asking to quit
        if (!started || askingToQuit) {
            return;
        }

        // Only move the ship and read keys while the ship is alive
        if (ship.isAlive()) {
            handleInput();
            ship.nextFrame();
        }

        // Move every asteroid and bullet one step
        for (Asteroid asteroid : asteroids) {
            asteroid.nextFrame();
        }

        for (Bullet bullet : bullets) {
            bullet.nextFrame();
        }

        checkCollisions();

        // Remove anything that was destroyed this frame
        asteroids.removeIf(asteroid -> !asteroid.isAlive());
        bullets.removeIf(bullet -> !bullet.isAlive());

        // Next wave: one more asteroid, and all of them faster
        if (asteroids.isEmpty() && ship.isAlive()) {
            wave++;
            createAsteroids(NUM_ASTEROIDS + wave - 1);
        }
    }

    /**
     * Applies the keys the player is pressing to the ship. Turning and
     * thrust last while a key is held. Shooting and hyperspace happen
     * once per key press.
     */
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

        // Fire one bullet with a sound, then wait for the next key press
        if (shootRequested) {
            bullets.add(ship.shoot());
            playSound(SHOOT_SOUND);
            shootRequested = false;
        }

        // Jump once, then wait for the next key press
        if (hyperspaceRequested) {
            ship.hyperspace();
            hyperspaceRequested = false;
        }
    }

    /**
     * Plays a sound file once. If the sound cannot be played, the game
     * keeps running without it.
     *
     * @param path the location of the .wav file
     */
    private void playSound(String path) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            // Free the sound when it finishes, so many sounds do not use up memory
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();
        } catch (UnsupportedAudioFileException | IOException
                | LineUnavailableException e) {
            // Missing or bad sound file: play the game without sound
        }
    }

    /**
     * Checks every asteroid for hits. A bullet that hits an asteroid
     * destroys both, adds points to the score and plays an explosion.
     * An asteroid that hits the ship destroys the ship and ends the game.
     */
    private void checkCollisions() {
        for (Asteroid asteroid : asteroids) {

            // Bullet hits asteroid: destroy both and add points. Checking
            // isAlive() stops one bullet from scoring twice.
            for (Bullet bullet : bullets) {
                if (bullet.isAlive() && asteroid.isAlive()
                        && bullet.collidesWith(asteroid)) {
                    bullet.destroy();
                    asteroid.destroy();
                    score += asteroid.getPoints();
                    playSound(EXPLOSION_SOUND);
                }
            }

            // Asteroid hits ship: the ship is destroyed, so save the score
            if (ship.isAlive() && asteroid.isAlive()
                    && ship.collidesWith(asteroid)) {
                ship.destroy();
                saveHighScore();
            }
        }
    }

    /**
     * Saves the score to the file if it beats the high score.
     */
    private void saveHighScore() {
        if (score > highScore) {
            highScore = score;
            highScoreFile.save(highScore);
        }
    }

    /**
     * Draws the game: a black background, every asteroid and bullet,
     * the ship, the score and the high score. When the ship is destroyed,
     * shows a game over message instead.
     *
     * @param g the graphics context to draw on
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Draw the background first so it does not cover anything
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Each object draws itself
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

        // Start screen: title and high score above the Play button
        if (!started) {
            drawCentered(g2, "ASTEROIDS", WINDOW_HEIGHT / 2 - TITLE_GAP);
            drawCentered(g2, "High score: " + highScore,
                    WINDOW_HEIGHT / 2 - TITLE_GAP + TEXT_GAP * 2);
            return;
        }

        // Quit question on top of the frozen game
        if (askingToQuit) {
            drawCentered(g2, "Quit game? Y/N", WINDOW_HEIGHT / 2);
            return;
        }

        // Show the score while playing, or game over when the ship is gone
        if (ship.isAlive()) {
            g2.drawString("Score: " + score + "   Wave: " + wave
                    + "   High score: " + highScore, SCORE_X, SCORE_Y);
        } else {
            drawCentered(g2, "GAME OVER", WINDOW_HEIGHT / 2 - TEXT_GAP);
            drawCentered(g2, "Score: " + score + "   High score: " + highScore,
                    WINDOW_HEIGHT / 2 + TEXT_GAP);
        }
    }

    /**
     * Draws text centered left to right on the screen.
     *
     * @param g2   the graphics context to draw on
     * @param text the text to draw
     * @param y    how far down the screen to draw it, in pixels
     */
    private void drawCentered(Graphics2D g2, String text, int y) {
        int width = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, (WINDOW_WIDTH - width) / 2, y);
    }

    /**
     * Remembers which key was pressed. Turning and thrust stay on until
     * the key is released. Shooting and hyperspace happen once.
     *
     * @param e information about the key
     */
    @Override
    public void keyPressed(KeyEvent e) {
        // While asking to quit, only Y and N do anything
        if (askingToQuit) {
            answerQuit(e.getKeyCode());
            return;
        }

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
            case KeyEvent.VK_Q:
                askingToQuit = started;
                break;
            default:
                break;
        }
    }

    /**
     * Handles the answer to "Quit game? Y/N". Y saves the high score and
     * closes the game. N goes back to the game.
     *
     * @param keyCode the key the player pressed
     */
    private void answerQuit(int keyCode) {
        if (keyCode == KeyEvent.VK_Y) {
            saveHighScore();
            System.exit(0);
        } else if (keyCode == KeyEvent.VK_N) {
            // Forget keys held before the question, so the ship does not
            // keep turning or thrusting by itself
            leftHeld = false;
            rightHeld = false;
            thrustHeld = false;
            askingToQuit = false;
        }
    }

    /**
     * Stops turning or thrust when that key is released.
     *
     * @param e information about the key
     */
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

    /**
     * Not used, but required by KeyListener.
     *
     * @param e information about the key
     */
    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }

    /**
     * Opens the game window and starts the game loop.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Create the window and end the program when it is closed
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