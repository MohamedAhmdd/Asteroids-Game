package asteroids;

import animation.AbstractAnimation;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.util.Random;

/**
 * Josh Tsen
 * The ship
 */
public class Ship extends GameObject {
    private static final int SIZE = 15;
    private static final double ROTATE_AMOUNT = 0.15;
    private static final double THRUST_POWER = 0.3;
    private static final double BULLET_SPEED = 8;
    private static final Random RANDOM = new Random();

    private final AbstractAnimation animation;

    public Ship(AbstractAnimation animation, double x, double y) {
        super(animation, x, y, 0, 0, new ThrustMovement(0, 0, 8, 0.99));
        this.animation = animation;
    }

    public void rotate(double direction) {
        setAngle(getAngle() + direction * ROTATE_AMOUNT);
    }

    public void thrust() {
        setDx(getDx() + Math.cos(getAngle()) * THRUST_POWER);
        setDy(getDy() + Math.sin(getAngle()) * THRUST_POWER);
    }

    public Bullet shoot() {
        double noseX = getX() + Math.cos(getAngle()) * SIZE;
        double noseY = getY() + Math.sin(getAngle()) * SIZE;
        double bulletDx = Math.cos(getAngle()) * BULLET_SPEED;
        double bulletDy = Math.sin(getAngle()) * BULLET_SPEED;
        return new Bullet(animation, noseX, noseY, bulletDx, bulletDy);
    }

    public void hyperspace() {
        setX(RANDOM.nextDouble() * animation.getWidth());
        setY(RANDOM.nextDouble() * animation.getHeight());
        setDx(0);
        setDy(0);
    }

    @Override
    public Shape getShape() {
        Polygon body = new Polygon(
                new int[] { SIZE, -SIZE * 2 / 3, -SIZE / 3, -SIZE * 2 / 3 },
                new int[] { 0, -SIZE / 2, 0, SIZE / 2 },
                4);

        AffineTransform transform = new AffineTransform();
        transform.translate(getX(), getY());
        transform.rotate(getAngle());
        return transform.createTransformedShape(body);
    }

    @Override
    public void paint(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.draw(getShape());
    }
}
