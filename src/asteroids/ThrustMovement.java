package asteroids;

/**
 * Josh Tsen
 * Movement for the ship: rotates with left/right and accelerates in the
 * direction it faces when thrusting. Keeps drifting when not thrusting.
 */
public class ThrustMovement implements MovementStrategy {
    private final double thrust;
    private final double turnSpeed;
    private final double maxSpeed;
    private final double drag;

    private boolean thrusting;
    private int turnDirection;

    public ThrustMovement(double thrust, double turnSpeed, double maxSpeed, double drag) {
        this.thrust = thrust;
        this.turnSpeed = turnSpeed;
        this.maxSpeed = maxSpeed;
        this.drag = drag;
    }

    @Override
    public void move(GameObject obj) {
        obj.setAngle(obj.getAngle() + turnDirection * turnSpeed);

        double dx = obj.getDx();
        double dy = obj.getDy();
        if (thrusting) {
            dx += Math.cos(obj.getAngle()) * thrust;
            dy += Math.sin(obj.getAngle()) * thrust;
        }

        dx *= drag;
        dy *= drag;

        double speed = Math.hypot(dx, dy);
        if (speed > maxSpeed) {
            dx = dx / speed * maxSpeed;
            dy = dy / speed * maxSpeed;
        }

        obj.setDx(dx);
        obj.setDy(dy);

        obj.setX(obj.getX() + dx);
        obj.setY(obj.getY() + dy);
    }

    public void setThrusting(boolean thrusting) { this.thrusting = thrusting; }
    public void setTurnDirection(int dir) { this.turnDirection = dir; }
}