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
 * screen. When a bullet hits it, a big asteroid splits into two
 * small ones, and a small one is destroyed.
 */

public class Asteroid extends GameObject {

    // Sizes an asteroid can be
    public static final int BIG = 2;
    public static final int SMALL = 1;

    // Corner points of the big rock shape (12 corners), measured from
    // its top-left corner. The big rock fits in a 40 by 40 box.
    private static final int[] ROCK_X= {10, 20, 30, 40, 32, 40, 28, 18, 10, 0, 4, 0};
    private static final int[] ROCK_Y = {0, 6, 0, 10, 18, 28, 40, 34, 40, 30, 20, 10};

    // Width and height of the big rock, in pixels
    private static final int BIG_WIDTH = 40;

    // Points the player gets for destroying a big and a small asteroid
    private static final int BIG_POINTS = 20;
    private static final int SMALL_POINTS = 50;

    // Used to send the pieces in random directions
    private static final Random RANDOM = new Random();

    // BIG or SMALL
    private int size;

    /**
     * Creates a big asteroid that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     */

    public Asteroid(AbstractAnimation animation, double x, double y, double dx, double dy){
        this(animation, x, y, dx, dy, BIG);
    }

    /**
     * Creates an asteroid of the given size that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     * @param size      BIG or SMALL
     */
    public Asteroid(AbstractAnimation animation, double x, double y, double dx, double dy,
            int size) {
        super(animation, x, y, dx, dy, new StraightMovement());
        this.size = size;
    }

    /**
     * Returns the size of the asteroid.
     *
     * @return BIG or SMALL
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the width and height of the asteroid, in pixels:
     * 40 for big and 20 for small.
     *
     * @return the width of the asteroid
     */
    public int getWidth() {
        if (size == BIG) {
            return BIG_WIDTH;
        } else {
            return BIG_WIDTH / 2;
        }
    }

     /**
     * Returns the points for destroying this asteroid. Smaller
     * asteroids are worth more.
     *
     * @return the points
     */
    public int getPoints() {
        if (size == BIG) {
            return BIG_POINTS;
        } else {
            return SMALL_POINTS;
        }
    }

    /**
     * Breaks a big asteroid into two small pieces that start at its
     * center and fly off in random directions at the same speed as the
     * big asteroid. A small asteroid does not split.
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
        double speed = Math.hypot(getDx(), getDy());

        for (int i = 0; i < 2; i++) {
            double direction = RANDOM.nextDouble() * 2 * Math.PI;
            pieces.add(new Asteroid(animation,
                    centerX - pieceWidth / 2.0, centerY - pieceWidth / 2.0,
                    Math.cos(direction) * speed, Math.sin(direction) * speed,
                    SMALL));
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
            xs[i] = ROCK_X[i] * getWidth() / BIG_WIDTH;
            ys[i] = ROCK_Y[i] * getWidth() / BIG_WIDTH;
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
