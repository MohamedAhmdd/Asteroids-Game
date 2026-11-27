package asteroids;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Mohamed Farah Mohamed
 * November 26, 2026
 *
 * Tests for the Asteroid class: moving, wrapping, shape, points
 * and collisions.
 */
public class AsteroidTest {

    // Allowed difference when comparing doubles
    private static final double DELTA = 0.001;

    // Fake 600 by 600 game screen used by every test
    private AnimationStub screen;

    /**
     * Creates a new fake screen before each test.
     */
    @BeforeEach
    public void setUp() {
        screen = new AnimationStub();
    }

    /**
     * The asteroid moves by dx and dy on one frame.
     */
    @Test
    public void testMovesInStraightLine() {
        Asteroid asteroid = new Asteroid(screen, 100, 200, 3, 2);

        // Move one frame: x goes up by 3, y goes up by 2
        asteroid.nextFrame();
        assertEquals(103, asteroid.getX(), DELTA);
        assertEquals(202, asteroid.getY(), DELTA);
    }
        /**
     * The asteroid moves the same amount on every frame.
     */
    @Test
    public void testMovesSameAmountEachFrame() {
        Asteroid asteroid = new Asteroid(screen, 100, 200, 3, 2);

        // Move three frames: 3 times dx and 3 times dy
        asteroid.nextFrame();
        asteroid.nextFrame();
        asteroid.nextFrame();
        assertEquals(109, asteroid.getX(), DELTA);
        assertEquals(206, asteroid.getY(), DELTA);
    }

    /**
     * Going off the right edge brings the asteroid back on the left.
     */
    @Test
    public void testWrapsRightToLeft() {
        // Start near the right edge, moving right
        Asteroid asteroid = new Asteroid(screen, 598, 300, 5, 0);

        // 598 + 5 = 603, which is past 600, so it wraps to 3
        asteroid.nextFrame();
        assertEquals(3, asteroid.getX(), DELTA);
    }

    /**
     * Going off the left edge brings the asteroid back on the right.
     */
    @Test
    public void testWrapsLeftToRight() {
        // Start near the left edge, moving left
        Asteroid asteroid = new Asteroid(screen, 2, 300, -5, 0);

        // 2 - 5 = -3, which is past 0, so it wraps to 597
        asteroid.nextFrame();
        assertEquals(597, asteroid.getX(), DELTA);
    }

    /**
     * Going off the bottom brings the asteroid back at the top.
     */
    @Test
    public void testWrapsBottomToTop() {
        // Start near the bottom, moving down
        Asteroid asteroid = new Asteroid(screen, 300, 598, 0, 5);

        // 598 + 5 = 603, which is past 600, so it wraps to 3
        asteroid.nextFrame();
        assertEquals(3, asteroid.getY(), DELTA);
    }

    /**
     * Going off the top brings the asteroid back at the bottom.
     */
    @Test
    public void testWrapsTopToBottom() {
        // Start near the top, moving up
        Asteroid asteroid = new Asteroid(screen, 300, 2, 0, -5);

        // 2 - 5 = -3, which is past 0, so it wraps to 597
        asteroid.nextFrame();
        assertEquals(597, asteroid.getY(), DELTA);
    }

    /**
     * An asteroid inside the screen does not wrap.
     */
    @Test
    public void testNoWrapInsideScreen() {
        Asteroid asteroid = new Asteroid(screen, 300, 300, 0, 0);
        asteroid.wrap();
        assertEquals(300, asteroid.getX(), DELTA);
        assertEquals(300, asteroid.getY(), DELTA);
    }
}