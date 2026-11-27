package asteroids;

import animation.AbstractAnimation;
import animation.AnimatedObject;
import java.awt.Shape;

/**
 * Mohamed Farah Mohamed
 * November 26, 2026
 *
 * The parent class for everything that moves in the game: the ship,
 * asteroids and bullets. It keeps the position and speed of the object,
 * moves it using its movement strategy, and wraps it around the screen.
 */

public abstract class GameObject implements AnimatedObject {
    // The game screen for width and height
    private AbstractAnimation animation;

    // How the object moves (Strategy pattern)
    private MovementStrategy movement;

    // Position on the screen, in pixels
    private double x;
    private double y;

    // Pixels moved on each frame
    private double dx;
    private double dy;

    // Direction the Object faces, in radians
    private double angle;

    // False once the object is destroyed
    private boolean alive = true;

    /**
     * Create a game Object
     * 
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels up or down each frame
     * @param movement  how the object moves
     * 
     */
    public GameObject(AbstractAnimation animation, double x, double y,
            double dx, double dy, MovementStrategy movement) {
        this.animation = animation;
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.movement = movement;
    }

    /**
     * Moves the object and wraps it around the screen
     */
    @Override
    public void nextFrame() {
        movement.move(this);
        wrap();
    }

    /**
     * Moves the object to the opposite edge if it goes off
     * the screen.
     */
    public void wrap() {
        int width = animation.getWidth();
        int height = animation.getHeight();

        if (x < 0) {
            x = x + width;
        } else if (x > width) {
            x = x - width;
        }

        if (y < 0) {
            y = y + height;
        } else if (y > height) {
            y = y - height;
        }
    }

    /**
     * Checks if this object touches another object.
     * 
     * @param other the other object
     * @return true if the shapes overlap
     */
    public boolean collidesWith(GameObject other) {
        return getShape().intersects(other.getShape().getBounds2D());
    }

    /**
     * Returns the shape of the Object
     * 
     * @return the shape used for drawing and collisions
     */
    public abstract Shape getShape();

    /**
     * changes how the object moves.
     * 
     * @param movement the new movement strategy
     */
    public void setMovement(MovementStrategy movement) {
        this.movement = movement;
    }

    /**
     * Marks the objects as destroyed.
     */
    public void destroy() {
        alive = false;
    }

    /**
     * @return true if the object is not destroyed
     */
    public boolean isAlive() {
        return alive;
    }

    /** @return the X position */
    public double getX() {
        return x;
    }

    /** @param x the new x position */
    public void setX(double x) {
        this.x = x;
    }

    /** @return the y position */
    public double getY() {
        return y;
    }

    /** @param y the new y position */
    public void setY(double y) {
        this.y = y;
    }

    /** @return pixels moved left or right each frame */
    public double getDx() {
        return dx;
    }

    /** @param dx pixels to move left or right each frame */
    public void setDx(double dx) {
        this.dx = dx;
    }

    /** @return pixels moved up or down each frame */
    public double getDy() {
        return dy;
    }

    /** @param dy pixels to move up or down each frame */
    public void setDy(double dy) {
        this.dy = dy;
    }

    /** @return the direction the object faces, in radians */
    public double getAngle() {
        return angle;
    }

    /** @param angle the new direction, in radians */
    public void setAngle(double angle) {
        this.angle = angle;
    }

}