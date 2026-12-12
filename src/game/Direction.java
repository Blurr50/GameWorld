package game;

import java.awt.event.KeyEvent;

/**
 * The directions a {@link GameObject} can move in.
 * <p>
 * The names describe movement <em>on screen</em>: {@link #LEFT} moves toward
 * smaller x and {@link #RIGHT} toward larger x. {@link #UP} moves toward
 * smaller y and {@link #DOWN} toward larger y. {@link #NONE} is standing still.
 */
public enum Direction {

	/** No movement. */
	NONE(0, 0),

	/** Toward the top of the canvas (decreasing y). */
	UP(0, -1),

	/** Toward the bottom of the canvas (increasing y). */
	DOWN(0, 1),

	/** Toward the left of the canvas (decreasing x). */
	LEFT(-1, 0),

	/** Toward the right of the canvas (increasing x). */
	RIGHT(1, 0);

	/** Horizontal step: -1, 0 or 1. */
	private final int dx;

	/** Vertical step: -1, 0 or 1. */
	private final int dy;

	Direction(int dx, int dy) {
		this.dx = dx;
		this.dy = dy;
	}

	/** @return -1 when moving left, 1 when moving right, otherwise 0 */
	public int getDx() {
		return dx;
	}

	/** @return -1 when moving up, 1 when moving down, otherwise 0 */
	public int getDy() {
		return dy;
	}

	/**
	 * @return the direction pointing the opposite way (a 180 degree turn);
	 *         {@link #NONE} for {@link #NONE}
	 */
	public Direction opposite() {
		switch (this) {
		case UP:
			return DOWN;
		case DOWN:
			return UP;
		case LEFT:
			return RIGHT;
		case RIGHT:
			return LEFT;
		default:
			return NONE;
		}
	}

	/**
	 * @return the direction after a 90 degree clockwise turn as seen on screen (up,
	 *         right, down, left, up, ...); {@link #NONE} for {@link #NONE}
	 */
	public Direction clockwise() {
		switch (this) {
		case UP:
			return RIGHT;
		case RIGHT:
			return DOWN;
		case DOWN:
			return LEFT;
		case LEFT:
			return UP;
		default:
			return NONE;
		}
	}

	/**
	 * Converts an arrow key code into a direction.
	 *
	 * @param keyCode a {@link KeyEvent} key code
	 * @return the matching direction, or {@code null} if the key is not an arrow
	 *         key
	 */
	public static Direction fromKeyCode(int keyCode) {
		switch (keyCode) {
		case KeyEvent.VK_UP:
			return UP;
		case KeyEvent.VK_DOWN:
			return DOWN;
		case KeyEvent.VK_LEFT:
			return LEFT;
		case KeyEvent.VK_RIGHT:
			return RIGHT;
		default:
			return null;
		}
	}
}
