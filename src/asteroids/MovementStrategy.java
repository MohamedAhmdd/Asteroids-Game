package asteroids;

/**
 * Mohamed Farah
 * Strategy pattern: decides how a GameObject moves each frame.
 * Different classes can implement this to move in different ways.
 */
public interface MovementStrategy {

    /**
     * moves the object for one frane
     * @param obj the object to move
     */
    void move(GameObject obj);
}