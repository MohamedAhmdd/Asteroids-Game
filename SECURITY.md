# Security Policy

## Supported Versions

Use this section to tell people about which versions of your project are
currently being supported with security updates.

| Version | Supported          |
| ------- | ------------------ |
| 5.1.x   | :white_check_mark: |
| 5.0.x   | :x:                |
| 4.0.x   | :white_check_mark: |
| < 4.0   | :x:                |

## Reporting a Vulnerability

Use this section to tell people how to report a vulnerability.

Tell them where to go, how often they can expect to get an update on a
reported vulnerability, what to expect if the vulnerability is accepted or
declined, etc.

public final class GameSecurity {

    private int score = 0;
    private long lastShotTime = 0;

    private static final double MAX_SPEED = 10.0;
    private static final long SHOT_DELAY = 200;

    // 1. Prevent invalid score manipulation
    public synchronized boolean addScore(int points) {
        if (points != 20 && points != 50 && points != 100) {
            System.out.println("Security: Invalid score.");
            return false;
        }

        if (score > Integer.MAX_VALUE - points) {
            return false;
        }

        score += points;
        return true;
    }

    // 2. Validate player movement
    public boolean validateMovement(double vx, double vy) {
        if (!Double.isFinite(vx) || !Double.isFinite(vy)) {
            return false;
        }

        return Math.hypot(vx, vy) <= MAX_SPEED;
    }

    // 3. Prevent rapid-fire cheating
    public synchronized boolean canShoot() {
        long currentTime = System.nanoTime() / 1_000_000;

        if (currentTime - lastShotTime < SHOT_DELAY) {
            return false;
        }

        lastShotTime = currentTime;
        return true;
    }

    // 4. Validate keyboard input
    public boolean validateInput(int key) {
        return key == 37 ||  // Left
               key == 38 ||  // Up
               key == 39 ||  // Right
               key == 40 ||  // Down
               key == 32;    // Space
    }

    // 5. Validate player lives
    public boolean validateLives(int lives) {
        return lives >= 0 && lives <= 3;
    }

    // 6. Secure score access
    public synchronized int getScore() {
        return score;
    }

    // 7. Reset security state
    public synchronized void resetGame() {
        score = 0;
        lastShotTime = 0;
    }
}

GameSecurity security = new GameSecurity();

// When an asteroid is destroyed
security.addScore(100);

// Before moving the spaceship
if (security.validateMovement(vx, vy)) {
    movePlayer();
}

// Before firing a bullet
if (security.canShoot()) {
    fireBullet();
}

// Display player score
System.out.println(security.getScore());
