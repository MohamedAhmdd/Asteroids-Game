package asteroids;

import animation.AbstractAnimation;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;

/**
 * Mohamed Farah Mohamed
 * November 26, 2026
 *
 * An asteroid that drifts in a straight line and wraps around the
 * screen. It is destroyed when a bullet hits it.
 */

public class Asteroid extends GameObject {

   
    // Corner points of the rock shape (12 corners), measured from
    // its top-left corner. The rock fits in a 40 by 40 box.
    private static final int[] ROCK_X= {10, 20, 30, 40, 32, 40, 28, 18, 10, 0, 4, 0};
    private static final int[] ROCK_Y = {0, 6, 0, 10, 18, 28, 40, 34, 40, 30, 20, 10};

    //Points the Player gets for destroying this asteroid
    private static final int POINTS = 20;

    /**
     * Creates an asteroid that moves in a straight line.
     *
     * @param animation the game screen
     * @param x         starting x position
     * @param y         starting y position
     * @param dx        pixels moved left or right each frame
     * @param dy        pixels moved up or down each frame
     */
    
    public Asteroid(AbstractAnimation animation, double x, double y, double dx, double dy){
        super(animation, x, y, dx,dy, new StraightMovement());

    }

     /**
     * Returns the points for destroying this asteroid.
     *
     * @return the points
     */
    public int getPoints() {
        return POINTS;
    }

    /**
     * Returns the rock shape at the asteroid's position.
     *
     * @return the asteroid's shape
     */
        @Override
    public Shape getShape() {
        Polygon rock = new Polygon(ROCK_X, ROCK_Y, ROCK_X.length);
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
