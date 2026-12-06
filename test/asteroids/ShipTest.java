package asteroids;

import static org.junit.jupiter.api.Assertions.assertEquals;

import animation.AbstractAnimation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Josh Tsen
 * Tests for Ship
 */
class ShipTest {
    private static final double EPS = 1e-9;
    private Ship ship;

    @BeforeEach
    void setUp() {
        ship = new Ship(null, 100, 100);
    }

    @Test
    void startsAtRestFacingRight() {
        assertEquals(0, ship.getDx(), EPS);
        assertEquals(0, ship.getDy(), EPS);
        assertEquals(0, ship.getAngle(), EPS);
    }

    @Test
    void rotateRightAddsRotateAmount() {
        ship.rotate(1);
        assertEquals(0.15, ship.getAngle(), EPS);
    }

    @Test
    void rotateLeftSubtractsRotateAmount() {
        ship.rotate(-1);
        assertEquals(-0.15, ship.getAngle(), EPS);
    }

    @Test
    void rotateDoesNotChangeVelocity() {
        ship.rotate(1);
        assertEquals(0, ship.getDx(), EPS);
        assertEquals(0, ship.getDy(), EPS);
    }

    @Test
    void thrustPushesInFacingDirection() {
        ship.thrust();
        assertEquals(0.3, ship.getDx(), EPS);
        assertEquals(0, ship.getDy(), EPS);
    }

    @Test
    void thrustAfterQuarterTurnPushesDown() {
        ship.setAngle(Math.PI / 2);
        ship.thrust();
        assertEquals(0, ship.getDx(), EPS);
        assertEquals(0.3, ship.getDy(), EPS);
    }

    @Test
    void thrustAddsUp() {
        ship.thrust();
        ship.thrust();
        assertEquals(0.6, ship.getDx(), EPS);
    }

    @Test
    void keepsDriftingWithLittleDrag() {
        ship.setDx(2);
        new ThrustMovement(0, 0, 8, 0.99).move(ship);
        assertEquals(1.98, ship.getDx(), EPS);
        assertEquals(101.98, ship.getX(), EPS);
    }

    @Test
    void speedIsCappedAtEight() {
        ship.setDx(300);
        ship.setDy(400);
        new ThrustMovement(0, 0, 8, 0.99).move(ship);
        assertEquals(8, Math.hypot(ship.getDx(), ship.getDy()), EPS);
    }

    @Test
    void shootFiresFromNoseInFacingDirection() {
        Bullet b = ship.shoot();
        assertEquals(115, b.getX(), EPS);
        assertEquals(100, b.getY(), EPS);
        assertEquals(8, b.getDx(), EPS);
        assertEquals(0, b.getDy(), EPS);
    }

    @Test
    void shootAfterQuarterTurnFiresDown() {
        ship.setAngle(Math.PI / 2);
        Bullet b = ship.shoot();
        assertEquals(100, b.getX(), EPS);
        assertEquals(115, b.getY(), EPS);
        assertEquals(0, b.getDx(), EPS);
        assertEquals(8, b.getDy(), EPS);
    }

    @Test
    void hyperspaceStaysOnScreenAndStops() {
        AbstractAnimation screen = new AbstractAnimation() {
            @Override
            protected void nextFrame() {
            }
        };
        screen.setSize(800, 600);
        Ship s = new Ship(screen, 100, 100);
        s.setDx(5);
        s.setDy(5);
        s.hyperspace();
        assertEquals(true, s.getX() >= 0 && s.getX() <= 800);
        assertEquals(true, s.getY() >= 0 && s.getY() <= 600);
        assertEquals(0, s.getDx(), EPS);
        assertEquals(0, s.getDy(), EPS);
    }

    @Test
    void shapeFollowsPosition() {
        assertEquals(true, ship.getShape().contains(100, 100));
        ship.setX(300);
        assertEquals(true, ship.getShape().contains(300, 100));
        assertEquals(false, ship.getShape().contains(100, 100));
    }
}