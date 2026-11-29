package asteroids;

import java.awt.Rectangle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Rectangle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Mohamed Farah Mohamed
 * November 28, 2026
 *
 * Tests for the Bullet class: moving and its lifetime.
 */
public class BulletTest {

    // Allowed difference when comparing doubles
    private static final double DELTA = 0.001;

    // Number of frames a bullet lasts (same as Bullet's LIFETIME)
    private static final int LIFETIME = 40;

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
     * The bullet moves by dx and dy on one frame.
     */
    @Test
    public void testMovesInStraightLine() {
        Bullet bullet = new Bullet(screen, 100, 200, 5, 0);

        // Move one frame: x goes up by 5, y stays the same
        bullet.nextFrame();
        assertEquals(105, bullet.getX(), DELTA);
        assertEquals(200, bullet.getY(), DELTA);
    }

    /**
     * A new bullet is alive.
     */
    @Test
    public void testNewBulletIsAlive() {
        Bullet bullet = new Bullet(screen, 100, 200, 5, 0);
        assertTrue(bullet.isAlive());
    }

    /**
     * The bullet is still alive one frame before its time runs out.
     */
    @Test
    public void testStillAliveBeforeLifetimeEnds() {
        Bullet bullet = new Bullet(screen, 100, 200, 5, 0);

        // Move 39 frames: framesLeft goes from 40 down to 1
        for (int i = 0; i < LIFETIME - 1; i++) {
            bullet.nextFrame();
        }
        assertTrue(bullet.isAlive());
    }

    /**
     * The bullet is destroyed when its time runs out.
     */
    @Test
    public void testDestroyedWhenLifetimeEnds() {
        Bullet bullet = new Bullet(screen, 100, 200, 5, 0);

        // Move 40 frames: framesLeft reaches 0
        for (int i = 0; i < LIFETIME; i++) {
            bullet.nextFrame();
        }
        assertFalse(bullet.isAlive());
    }
    /**
     * The bullet's shape is a 4 by 4 circle at its position.
     */
    @Test
    public void testShapeIsAtBulletPosition() {
        Bullet bullet = new Bullet(screen, 100, 200, 5, 0);

        // The box around the circle should start at the bullet's position
        Rectangle box = bullet.getShape().getBounds();
        assertEquals(100, box.x);
        assertEquals(200, box.y);
        assertEquals(4, box.width);
        assertEquals(4, box.height);
    }

    /**
     * Going off the right edge brings the bullet back on the left.
     */
    @Test
    public void testWrapsRightToLeft() {
        Bullet bullet = new Bullet(screen, 598, 300, 5, 0);

        // 598 + 5 = 603, which is past 600, so it wraps to 3
        bullet.nextFrame();
        assertEquals(3, bullet.getX(), DELTA);
    }

    /**
     * A bullet that touches an asteroid collides with it.
     */
    @Test
    public void testCollidesWithAsteroid() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0);
        Bullet bullet = new Bullet(screen, 110, 110, 0, 0);
        assertTrue(bullet.collidesWith(asteroid));
    }

    /**
     * A bullet far from an asteroid does not collide with it.
     */
    @Test
    public void testNoCollisionWhenFarFromAsteroid() {
        Asteroid asteroid = new Asteroid(screen, 100, 100, 0, 0);
        Bullet bullet = new Bullet(screen, 400, 400, 0, 0);
        assertFalse(bullet.collidesWith(asteroid));
    }
}