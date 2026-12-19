package asteroids;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Rectangle;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Mohamed Farah Mohamed
 * November 27, 2026
 *
 * Tests for the Asteroid class: moving, wrapping, shape, points,
 * splitting and collisions.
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

    /**
     * A new asteroid is big by default.
     */
    @Test
    public void testDefaultSizeIsBig() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0);
        assertEquals(Asteroid.BIG, asteroid.getSize());
    }

    /**
     * A big asteroid is worth 20 points.
     */
    @Test
    public void testGetPoints() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0);
        assertEquals(20, asteroid.getPoints());
    }

    /**
     * A small asteroid is worth 50 points.
     */
    @Test
    public void testSmallGetPoints() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0, Asteroid.SMALL);
        assertEquals(50, asteroid.getPoints());
    }

    /**
     * A big asteroid splits into two small asteroids.
     */
    @Test
    public void testBigSplitsIntoTwoSmall() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 3, 4);
        List<Asteroid> pieces = asteroid.split(screen);
        assertEquals(2, pieces.size());
        for (Asteroid piece : pieces) {
            assertEquals(Asteroid.SMALL, piece.getSize());
        }
    }

    /**
     * The small pieces move at the same speed as the big asteroid,
     * only in a different direction.
     */
    @Test
    public void testPiecesKeepSameSpeed() {
        // Speed of the big asteroid is hypot(3, 4) = 5
        Asteroid asteroid = new Asteroid(screen, 100, 100, 3, 4);
        for (Asteroid piece : asteroid.split(screen)) {
            assertEquals(5, Math.hypot(piece.getDx(), piece.getDy()), DELTA);
        }
    }

    /**
     * The small pieces start centered where the big asteroid was.
     */
    @Test
    public void testPiecesStartAtCenter() {
        // Big asteroid covers 100..140, so its center is 120. A small
        // piece is 20 wide, so it starts at 120 - 10 = 110.
        Asteroid asteroid = new Asteroid(screen, 100, 100, 3, 4);
        for (Asteroid piece : asteroid.split(screen)) {
            assertEquals(110, piece.getX(), DELTA);
            assertEquals(110, piece.getY(), DELTA);
        }
    }

    /**
     * A small asteroid does not split: it just disappears.
     */
    @Test
    public void testSmallDoesNotSplit() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 3, 4, Asteroid.SMALL);
        assertTrue(asteroid.split(screen).isEmpty());
    }

    /**
     * The rock shape is moved to the asteroid's position and is
     * 40 by 40 pixels.
     */
    @Test
    public void testShapeIsAtAsteroidPosition() {
        Asteroid asteroid = new Asteroid(screen, 100, 200, 0, 0);

        // The box around the rock should start at the asteroid's position
        Rectangle box = asteroid.getShape().getBounds();
        assertEquals(100, box.x);
        assertEquals(200, box.y);
        assertEquals(40, box.width);
        assertEquals(40, box.height);
    }

    /**
     * The small rock is the same shape at half the size: 20 by 20 pixels.
     */
    @Test
    public void testSmallShapeIsHalfSize() {
        Asteroid asteroid = new Asteroid(screen, 100, 200, 0, 0, Asteroid.SMALL);
        Rectangle box = asteroid.getShape().getBounds();
        assertEquals(100, box.x);
        assertEquals(200, box.y);
        assertEquals(20, box.width);
        assertEquals(20, box.height);
    }

    /**
     * Two asteroids that overlap collide.
     */
    @Test
    public void testCollidesWhenOverlapping() {
        Asteroid first = new Asteroid(screen, 100, 100, 0, 0);
        Asteroid second = new Asteroid(screen, 110, 110, 0, 0);
        assertTrue(first.collidesWith(second));
    }

    /**
     * Two asteroids far apart do not collide.
     */
    @Test
    public void testNoCollisionWhenFarApart() {
        Asteroid first = new Asteroid(screen, 100, 100, 0, 0);
        Asteroid second = new Asteroid(screen, 400, 400, 0, 0);
        assertFalse(first.collidesWith(second));
    }

    /**
     * A destroyed asteroid is no longer alive.
     */
    @Test
    public void testDestroy() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0);
        assertTrue(asteroid.isAlive());

        asteroid.destroy();
        assertFalse(asteroid.isAlive());
    }
}