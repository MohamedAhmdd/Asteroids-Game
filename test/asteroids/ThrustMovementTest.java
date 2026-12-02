package asteroids;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Josh Tsen
 * Tests for ThrustMovement
 */
class ThrustMovementTest {
    private static final double EPS = 1e-9;

    private static class TestObject extends GameObject {
        TestObject(MovementStrategy m) {
            super(null, 100, 100, 0, 0, m);
        }

        @Override
        public Shape getShape() {
            return new Rectangle(0, 0, 1, 1);
        }

        @Override
        public void paint(Graphics2D g) {
        }
    }

    private ThrustMovement movement;
    private GameObject obj;

    @BeforeEach
    void setUp() {
        movement = new ThrustMovement(1, 0.5, 10, 1.0);
        obj = new TestObject(movement);
    }

    @Test
    void staysStillWithNoInput() {
        movement.move(obj);
        assertEquals(100, obj.getX(), EPS);
        assertEquals(100, obj.getY(), EPS);
        assertEquals(0, obj.getAngle(), EPS);
    }

    @Test
    void thrustAcceleratesInFacingDirection() {
        movement.setThrusting(true);
        movement.move(obj);
        assertEquals(1, obj.getDx(), EPS);
        assertEquals(0, obj.getDy(), EPS);
        assertEquals(101, obj.getX(), EPS);
    }

    @Test
    void thrustKeepsAddingSpeed() {
        movement.setThrusting(true);
        movement.move(obj);
        movement.move(obj);
        assertEquals(2, obj.getDx(), EPS);
        assertEquals(103, obj.getX(), EPS);
    }

    @Test
    void keepsDriftingAfterThrustStops() {
        movement.setThrusting(true);
        movement.move(obj);
        movement.setThrusting(false);
        movement.move(obj);
        assertEquals(1, obj.getDx(), EPS);
        assertEquals(102, obj.getX(), EPS);
    }

    @Test
    void turnRightIncreasesAngle() {
        movement.setTurnDirection(1);
        movement.move(obj);
        assertEquals(0.5, obj.getAngle(), EPS);
    }

    @Test
    void turnLeftDecreasesAngle() {
        movement.setTurnDirection(-1);
        movement.move(obj);
        assertEquals(-0.5, obj.getAngle(), EPS);
    }

    @Test
    void turningDoesNotChangeVelocity() {
        obj.setDx(3);
        movement.setTurnDirection(1);
        movement.move(obj);
        assertEquals(3, obj.getDx(), EPS);
        assertEquals(0, obj.getDy(), EPS);
    }

    @Test
    void thrustAfterQuarterTurnPushesDown() {
        obj.setAngle(Math.PI / 2);
        movement.setThrusting(true);
        movement.move(obj);
        assertEquals(0, obj.getDx(), EPS);
        assertEquals(1, obj.getDy(), EPS);
    }

    @Test
    void dragSlowsTheObject() {
        ThrustMovement withDrag = new ThrustMovement(1, 0.5, 10, 0.5);
        obj.setDx(4);
        withDrag.move(obj);
        assertEquals(2, obj.getDx(), EPS);
    }

    @Test
    void speedIsCapped() {
        obj.setDx(30);
        obj.setDy(40);
        movement.move(obj);
        assertEquals(10, Math.hypot(obj.getDx(), obj.getDy()), EPS);
        assertEquals(6, obj.getDx(), EPS);
        assertEquals(8, obj.getDy(), EPS);
    }
}