package asteroids;

/**
 * Mohamed Farah Mohamed
 * November 26, 2026
 *
 * A movement strategy that moves an object in a straight line at the
 * same speed on every frame. Used by asteroids and bullets.
 */
public class StraightMovement implements MovementStrategy {
    /**
     * Moves the object by its speed in the X and Y directions.
     * 
     * @param obj the game object to move
     */
    @Override
    public void move(GameObject obj) {
        obj.setX(obj.getX() + obj.getDx());
        obj.setY(obj.getY() + obj.getDy());
    }
}
