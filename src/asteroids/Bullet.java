package asteroids;

import animation.AbstractAnimation;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;

/**
 * Mohamed Farah Mohamed
 * November 28, 2026
 *
 * A bullet fired by the ship. It moves in a straight line and
 * disappears after a short time.
 */
public class Bullet extends GameObject {

    // Width and height of the bullet, in pixels
    private static final int SIZE = 4;

    // Number of frames the bullet lasts before it disappears
    private static final int LIFETIME = 40;

    // Frames left before the bullet disappears
    private int framesLeft = LIFETIME;

    /**
     * Creates a bullet that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     */
    public Bullet(AbstractAnimation animation, double x, double y,
            double dx, double dy) {
        super(animation, x, y, dx, dy, new StraightMovement());
    }
 /**
     * Moves the bullet and counts down its lifetime. When the time
     * runs out, the bullet is destroyed.
     */
    @Override
    public void nextFrame() {
        super.nextFrame();
        framesLeft--;

        if (framesLeft <= 0) {
            destroy();
        }
    }

    /**
     * Returns a small circle at the bullet's position.
     *
     * @return the bullet's shape
     */
    @Override
    public Shape getShape() {
        return new Ellipse2D.Double(getX(), getY(), SIZE, SIZE);
    }

    /**
     * Draws the bullet as a small white dot.
     *
     * @param g the graphics context to draw on
     */
    @Override
    public void paint(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fill(getShape());
    }
}