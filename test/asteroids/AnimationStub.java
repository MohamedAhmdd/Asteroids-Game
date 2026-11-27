package asteroids;

import animation.AbstractAnimation;

/**
 * Mohamed Farah Mohamed
 * November 26, 2026
 *
 * A fake game screen used only for testing. It does not open a window
 * and always reports the same width and height.
 */
public class AnimationStub extends AbstractAnimation {

    // Width and height of the fake screen, in pixels
    public static final int SCREEN_SIZE = 600;

    /**
     * Returns the width of the fake screen.
     *
     * @return the screen width
     */
    @Override
    public int getWidth() {
        return SCREEN_SIZE;
    }

    /**
     * Returns the height of the fake screen.
     *
     * @return the screen height
     */
    @Override
    public int getHeight() {
        return SCREEN_SIZE;
    }

    /**
     * Does nothing, because the tests do not run the animation.
     */
    @Override
    protected void nextFrame() {
        // Not needed for tests
    }
}