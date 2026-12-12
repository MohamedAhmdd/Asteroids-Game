package asteroids;

import animation.AbstractAnimation;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Mohamed Farah Mohamed, Josh Tsen
 * November 26, 2026
 *
 * An asteroid that drifts in a straight line and wraps around the
 * screen. When a bullet hits it, a large asteroid splits into two
 * medium ones, a medium one splits into two small ones, and a small
 * one is destroyed.
 */

public class Asteroid extends GameObject {

    // Sizes an asteroid can be
    public static final int LARGE = 3;
    public static final int MEDIUM = 2;
    public static final int SMALL = 1;

    // Corner points of the large rock shape (12 corners), measured from
    // its top-left corner. The large rock fits in a 40 by 40 box.
    private static final int[] ROCK_X= {10, 20, 30, 40, 32, 40, 28, 18, 10, 0, 4, 0};
    private static final int[] ROCK_Y = {0, 6, 0, 10, 18, 28, 40, 34, 40, 30, 20, 10};

    // Width and height of the large rock, in pixels
    private static final int LARGE_WIDTH = 40;

    // Points the player gets for destroying a large, medium and small asteroid
    private static final int LARGE_POINTS = 20;
    private static final int MEDIUM_POINTS = 50;
    private static final int SMALL_POINTS = 100;

    // How much faster the pieces move than the asteroid they came from
    private static final double SPLIT_SPEEDUP = 1.5;

    // Used to send the pieces in random directions
    private static final Random RANDOM = new Random();

    // LARGE, MEDIUM or SMALL
    private int size;

    /**
     * Creates a large asteroid that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     */

    public Asteroid(AbstractAnimation animation, double x, double y, double dx, double dy){
        this(animation, x, y, dx, dy, LARGE);
    }

    /**
     * Creates an asteroid of the given size that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     * @param size      LARGE, MEDIUM or SMALL
     */
    public Asteroid(AbstractAnimation animation, double x, double y, double dx, double dy,
            int size) {
        super(animation, x, y, dx, dy, new StraightMovement());
        this.size = size;
    }

    /**
     * Returns the size of the asteroid.
     *
     * @return LARGE, MEDIUM or SMALL
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the width and height of the asteroid, in pixels:
     * 40 for large, 20 for medium and 10 for small.
     *
     * @return the width of the asteroid
     */
    public int getWidth() {
        if (size == LARGE) {
            return LARGE_WIDTH;
        } else if (size == MEDIUM) {
            return LARGE_WIDTH / 2;
        } else {
            return LARGE_WIDTH / 4;
        }
    }

     /**
     * Returns the points for destroying this asteroid. Smaller
     * asteroids are worth more.
     *
     * @return the points
     */
    public int getPoints() {
        if (size == LARGE) {
            return LARGE_POINTS;
        } else if (size == MEDIUM) {
            return MEDIUM_POINTS;
        } else {
            return SMALL_POINTS;
        }
    }

    /**
     * Breaks the asteroid into two smaller pieces that start at its
     * center and fly off faster in random directions. A small asteroid
     * does not split.
     *
     * @param animation the game screen
     * @return the two pieces, or an empty list for a small asteroid
     */
    public List<Asteroid> split(AbstractAnimation animation) {
        List<Asteroid> pieces = new ArrayList<>();
        if (size == SMALL) {
            return pieces;
        }

        int pieceWidth = getWidth() / 2;
        double centerX = getX() + getWidth() / 2.0;
        double centerY = getY() + getWidth() / 2.0;
        double speed = Math.hypot(getDx(), getDy()) * SPLIT_SPEEDUP + 0.5;

        for (int i = 0; i < 2; i++) {
            double direction = RANDOM.nextDouble() * 2 * Math.PI;
            pieces.add(new Asteroid(animation,
                    centerX - pieceWidth / 2.0, centerY - pieceWidth / 2.0,
                    Math.cos(direction) * speed, Math.sin(direction) * speed,
                    size - 1));
        }
        return pieces;
    }

    /**
     * Returns the rock shape at the asteroid's position, scaled to
     * its size.
     *
     * @return the asteroid's shape
     */
        @Override
    public Shape getShape() {
        int[] xs = new int[ROCK_X.length];
        int[] ys = new int[ROCK_Y.length];
        for (int i = 0; i < ROCK_X.length; i++) {
            xs[i] = ROCK_X[i] * getWidth() / LARGE_WIDTH;
            ys[i] = ROCK_Y[i] * getWidth() / LARGE_WIDTH;
        }
        Polygon rock = new Polygon(xs, ys, xs.length);
        rock.translate((int) getX(), (int) getY());
        return rock;
    }

    /**
     * Draws the asteroid as a white rock outline.
     *
     * @param g the graphics context to draw on
     */
    @Override
    public void paint(Graphics2D g){
        g.setColor(Color.WHITE);
        g.draw(getShape());
    }

}
