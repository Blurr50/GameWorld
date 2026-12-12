package game;

/**
 * Constants describing the direction a {@link GameObject} is moving.
 * <p>
 * Note: because of how the arrow keys are mapped in this project, {@link #LEFT}
 * moves an object toward +x (right on screen) and {@link #RIGHT} moves it
 * toward -x (left on screen).
 */
public class Direction {

	/** No movement. */
	public static final int NONE = 0;

	/** Moves toward the top of the canvas (decreasing y). */
	public static final int UP = 1;

	/** Moves toward +x (right on screen). */
	public static final int LEFT = 2;

	/** Moves toward the bottom of the canvas (increasing y). */
	public static final int DOWN = 3;

	/** Moves toward -x (left on screen). */
	public static final int RIGHT = 4;

}
