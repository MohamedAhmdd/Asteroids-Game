package asteroids;

import animation.AbstractAnimation;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.util.Random;

/**
 * Josh Tsen
 * A flying saucer.
 */
public class Saucer extends GameObject {
    private static final int[] SHAPE_X = { -15, -6, -3, 3, 6, 15, 6, -6 };
    private static final int[] SHAPE_Y = { 0, -5, -9, -9, -5, 0, 5, 5 };
    private static final double SPEED = 2;
    private static final int SHOOT_DELAY = 20;
    private static final int TURN_DELAY = 60;
    private static final double BULLET_SPEED = 6;
    private static final double AIM_ERROR = 0.3;
    private static final int POINTS = 200;
    private static final Random RANDOM = new Random();

    private final AbstractAnimation animation;
    private int framesUntilShot = SHOOT_DELAY;
    private int framesUntilTurn = TURN_DELAY;
    private double distanceTraveled = 0;

    public Saucer(AbstractAnimation animation, double x, double y, boolean movingRight) {
        super(animation, x, y, movingRight ? SPEED : -SPEED, 0, new StraightMovement());
        this.animation = animation;
    }

    @Override
    public void nextFrame() {
        super.nextFrame();
        distanceTraveled += Math.abs(getDx());
        if (distanceTraveled >= animation.getWidth()) {
            destroy();
        }

        framesUntilShot--;
        framesUntilTurn--;
        if (framesUntilTurn <= 0) {
            setDy((RANDOM.nextInt(3) - 1) * SPEED / 2);
            framesUntilTurn = TURN_DELAY;
        }
    }

    public boolean readyToShoot() {
        return framesUntilShot <= 0;
    }

    public Bullet shootAt(double targetX, double targetY) {
        framesUntilShot = SHOOT_DELAY;
        double aim = Math.atan2(targetY - getY(), targetX - getX())
                + (RANDOM.nextDouble() * 2 - 1) * AIM_ERROR;
        return new Bullet(animation, getX(), getY(),
                Math.cos(aim) * BULLET_SPEED, Math.sin(aim) * BULLET_SPEED);
    }

    public int getPoints() {
        return POINTS;
    }

    @Override
    public Shape getShape() {
        Polygon body = new Polygon(SHAPE_X, SHAPE_Y, SHAPE_X.length);
        body.translate((int) getX(), (int) getY());
        return body;
    }

    @Override
    public void paint(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.draw(getShape());
        int x = (int) getX();
        int y = (int) getY();
        g.drawLine(x - 15, y, x + 15, y);
        g.drawLine(x - 6, y - 5, x + 6, y - 5);
    }
}
