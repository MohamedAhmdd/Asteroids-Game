package asteroids;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.awt.event.KeyEvent;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Josh Tsen
 * Tests for AsteroidsGame
 */
class AsteroidsGameTest {
    private static final double EPS = 1e-9;
    private AsteroidsGame game;

    @BeforeEach
    void setUp() {
        game = new AsteroidsGame();
        game.setSize(600, 600);
        clickButton("Play");
    }

    private JButton findButton(String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
        for (Component component : game.getComponents()) {
            if (component instanceof JButton && ((JButton) component).getText().equals(text)) {
                return (JButton) component;
            }
        }
        return null;
    }

    private void clickButton(String text) {
        try {
            findButton(text).doClick(0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void press(int key) {
        game.keyPressed(new KeyEvent(game, KeyEvent.KEY_PRESSED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
    }

    private void release(int key) {
        game.keyReleased(new KeyEvent(game, KeyEvent.KEY_RELEASED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
    }

    private Asteroid onlyAsteroid(double x, double y, int size) {
        game.getAsteroids().clear();
        Asteroid asteroid = new Asteroid(game, x, y, 0, 0, size);
        game.getAsteroids().add(asteroid);
        return asteroid;
    }

    private void addFarAwayAsteroid() {
        game.getAsteroids().add(new Asteroid(game, 500, 500, 0, 0, Asteroid.LARGE));
    }

    @Test
    void nothingMovesBeforePlayIsClicked() {
        AsteroidsGame unstarted = new AsteroidsGame();
        unstarted.setSize(600, 600);
        Asteroid asteroid = unstarted.getAsteroids().get(0);
        double startX = asteroid.getX();
        unstarted.nextFrame();
        assertEquals(false, unstarted.isStarted());
        assertEquals(startX, asteroid.getX(), EPS);
    }

    @Test
    void playButtonStartsGame() {
        assertEquals(true, game.isStarted());
    }

    @Test
    void startsWithFiveLargeAsteroids() {
        assertEquals(5, game.getAsteroids().size());
        for (Asteroid asteroid : game.getAsteroids()) {
            assertEquals(Asteroid.LARGE, asteroid.getSize());
        }
    }

    @Test
    void startsWithScoreZeroWaveOneAndShipInCenter() {
        assertEquals(0, game.getScore());
        assertEquals(1, game.getWave());
        assertEquals(true, game.getShip().isAlive());
        assertEquals(300, game.getShip().getX(), EPS);
        assertEquals(300, game.getShip().getY(), EPS);
    }

    @Test
    void asteroidsStartAwayFromShip() {
        for (Asteroid asteroid : game.getAsteroids()) {
            double distance = Math.hypot(asteroid.getX() - 300, asteroid.getY() - 300);
            assertEquals(true, distance >= 120);
        }
    }

    @Test
    void spaceFiresOneBullet() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        press(KeyEvent.VK_SPACE);
        game.nextFrame();
        assertEquals(1, game.getBullets().size());
        game.nextFrame();
        assertEquals(1, game.getBullets().size());
    }

    @Test
    void holdingLeftRotatesEveryFrameUntilReleased() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        press(KeyEvent.VK_LEFT);
        game.nextFrame();
        game.nextFrame();
        assertEquals(-0.30, game.getShip().getAngle(), EPS);
        release(KeyEvent.VK_LEFT);
        game.nextFrame();
        assertEquals(-0.30, game.getShip().getAngle(), EPS);
    }

    @Test
    void holdingUpThrustsShip() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        press(KeyEvent.VK_UP);
        game.nextFrame();
        assertEquals(0.297, game.getShip().getDx(), EPS);
    }

    @Test
    void shootingLargeAsteroidSplitsIntoTwoMedium() {
        onlyAsteroid(100, 100, Asteroid.LARGE);
        game.getBullets().add(new Bullet(game, 110, 110, 0, 0));
        game.nextFrame();
        assertEquals(20, game.getScore());
        assertEquals(2, game.getAsteroids().size());
        for (Asteroid piece : game.getAsteroids()) {
            assertEquals(Asteroid.MEDIUM, piece.getSize());
        }
    }

    @Test
    void shootingMediumAsteroidSplitsIntoTwoSmall() {
        onlyAsteroid(100, 100, Asteroid.MEDIUM);
        game.getBullets().add(new Bullet(game, 105, 105, 0, 0));
        game.nextFrame();
        assertEquals(50, game.getScore());
        assertEquals(2, game.getAsteroids().size());
        for (Asteroid piece : game.getAsteroids()) {
            assertEquals(Asteroid.SMALL, piece.getSize());
        }
    }

    @Test
    void shootingSmallAsteroidDestroysItWithoutSplitting() {
        onlyAsteroid(100, 100, Asteroid.SMALL);
        addFarAwayAsteroid();
        game.getBullets().add(new Bullet(game, 102, 102, 0, 0));
        game.nextFrame();
        assertEquals(100, game.getScore());
        assertEquals(1, game.getAsteroids().size());
    }

    @Test
    void clearingAllAsteroidsStartsBiggerWave() {
        game.getAsteroids().clear();
        game.nextFrame();
        assertEquals(2, game.getWave());
        assertEquals(6, game.getAsteroids().size());
    }

    @Test
    void asteroidHittingShipEndsGame() {
        onlyAsteroid(290, 290, Asteroid.LARGE);
        game.nextFrame();
        assertEquals(false, game.getShip().isAlive());
    }

    @Test
    void restartButtonAppearsWhenShipDies() throws Exception {
        assertEquals(null, findButton("Restart"));
        onlyAsteroid(290, 290, Asteroid.LARGE);
        game.nextFrame();
        assertEquals(true, findButton("Restart") != null);
    }

    @Test
    void restartStartsNewGame() throws Exception {
        onlyAsteroid(100, 100, Asteroid.LARGE);
        game.getBullets().add(new Bullet(game, 110, 110, 0, 0));
        game.nextFrame();
        game.getShip().setX(50);
        assertEquals(20, game.getScore());

        game.restartGame();
        assertEquals(true, game.getShip().isAlive());
        assertEquals(300, game.getShip().getX(), EPS);
        assertEquals(300, game.getShip().getY(), EPS);
        assertEquals(0, game.getScore());
        assertEquals(1, game.getWave());
        assertEquals(5, game.getAsteroids().size());
        assertEquals(null, game.getSaucer());
    }

    @Test
    void clickingRestartRemovesButtonAndRevivesShip() throws Exception {
        onlyAsteroid(290, 290, Asteroid.LARGE);
        game.nextFrame();
        clickButton("Restart");
        assertEquals(true, game.getShip().isAlive());
        assertEquals(null, findButton("Restart"));
    }

    @Test
    void saucerAppearsAfterDelay() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        assertEquals(null, game.getSaucer());
        for (int i = 0; i < 300; i++) {
            game.nextFrame();
        }
        assertEquals(true, game.getSaucer() != null);
    }

    @Test
    void saucerShootsAtShip() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        game.spawnSaucer();
        Saucer saucer = game.getSaucer();
        saucer.setX(100);
        saucer.setY(300);
        saucer.setDx(0);
        for (int i = 0; i < 20; i++) {
            game.nextFrame();
        }
        assertEquals(1, game.getSaucerBullets().size());
        assertEquals(true, game.getSaucerBullets().get(0).getDx() > 0);
    }

    @Test
    void saucerBulletKillsShip() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        game.getSaucerBullets().add(new Bullet(game, 300, 300, 0, 0));
        game.nextFrame();
        assertEquals(false, game.getShip().isAlive());
    }

    @Test
    void shootingSaucerScoresAndRemovesIt() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        game.spawnSaucer();
        Saucer saucer = game.getSaucer();
        saucer.setX(100);
        saucer.setY(100);
        saucer.setDx(0);
        game.getBullets().add(new Bullet(game, 100, 100, 0, 0));
        game.nextFrame();
        assertEquals(200, game.getScore());
        assertEquals(null, game.getSaucer());
    }

    @Test
    void saucerLeavesAfterCrossingScreen() {
        onlyAsteroid(10, 10, Asteroid.LARGE);
        game.spawnSaucer();
        for (int i = 0; i < 305; i++) {
            game.nextFrame();
        }
        assertEquals(null, game.getSaucer());
    }
}
