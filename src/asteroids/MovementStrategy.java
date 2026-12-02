package asteroids;

/**
 * Mohamed Farah Mohamed
 * November 25, 2026
 *
 * Strategy pattern interface. It decides how a GameObject moves on each
 * frame. Different classes implement it to move in different ways.
 */
public interface MovementStrategy {

    /**
     * moves the object for one frame
     * @param obj the object to move
     */
    void move(GameObject obj);
}