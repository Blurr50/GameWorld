package game;

import java.awt.Component;
import java.awt.Graphics;
import java.util.List;
import javax.swing.Icon;

/**
 * Base class for everything that appears on the {@link Canvas}.
 * <p>
 * A game object has an x/y location, a velocity, a direction (one of the
 * constants in {@link Direction}) and a list of images, one of which is shown
 * at a time. Subclasses decide how they move ({@link #move(Canvas)}) and which
 * image to show ({@link #setImage()}).
 * <p>
 * Note: in this project {@link Direction#LEFT} moves an object toward +x (right
 * on screen) and {@link Direction#RIGHT} moves it toward -x (left on screen).
 */
public abstract class GameObject {

	/** Objects turn around when they get this many pixels from an edge. */
	public static final int BORDER_MARGIN = 50;

	/** Horizontal position of the object's top-left corner, in pixels. */
	private int x;

	/** Vertical position of the object's top-left corner, in pixels. */
	private int y;

	/** Number of pixels the object moves per timer tick. */
	private int velocity;

	/** Current direction, one of the {@link Direction} constants. */
	private int direction;

	/** Direction the object moves in when the player is not controlling it. */
	private int defaultDirection;

	/** The images this object can display. */
	protected List<Icon> imageList;

	/** Index into {@link #imageList} of the image currently displayed. */
	protected int currentImage;

	/**
	 * Creates a stationary game object.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public GameObject(int x, int y) {
		this.x = x;
		this.y = y;
		velocity = 0;
		currentImage = 0;
	}

	/**
	 * Remembers the current direction as this object's default behavior.
	 * {@link Canvas#addGameObject(GameObject)} calls this so that the direction set
	 * in the constructor becomes the default.
	 */
	public void rememberDefaultDirection() {
		defaultDirection = direction;
	}

	/**
	 * Puts the object back to its default direction. Called when the player
	 * switches control to a different object.
	 */
	public void resetToDefaultDirection() {
		direction = defaultDirection;
	}

	/**
	 * Draws the current image at this object's location.
	 *
	 * @param c the component being painted on
	 * @param g the graphics context to draw with
	 */
	public void draw(Component c, Graphics g) {
		imageList.get(currentImage).paintIcon(c, g, x, y);
	}

	/**
	 * Changes direction if the object is within {@link #BORDER_MARGIN} pixels of an
	 * edge <em>and</em> is heading toward that edge. Only reacting when heading
	 * toward the edge stops the object from flip-flopping every tick while it is
	 * still inside the margin. The new direction comes from
	 * {@link #getBounceDirection(int)}.
	 *
	 * @param c the component whose size defines the borders
	 */
	public void bounceOffBorder(Component c) {
		Icon icon = getCurrentImage();
		int width = icon.getIconWidth();
		int height = icon.getIconHeight();
		boolean nearEdge = false;

		switch (direction) {
		case Direction.UP: // moves toward y = 0
			nearEdge = y < BORDER_MARGIN;
			break;
		case Direction.DOWN: // moves toward the bottom edge
			nearEdge = y + height > c.getHeight() - BORDER_MARGIN;
			break;
		case Direction.LEFT: // moves toward the right edge (+x)
			nearEdge = x + width > c.getWidth() - BORDER_MARGIN;
			break;
		case Direction.RIGHT: // moves toward the left edge (-x)
			nearEdge = x < BORDER_MARGIN;
			break;
		default:
			break;
		}

		if (nearEdge) {
			direction = getBounceDirection(direction);
		}
	}

	/**
	 * Chooses the direction to take after reaching a border. By default the object
	 * reverses (a 180 degree turn). Subclasses can override this to turn
	 * differently.
	 *
	 * @param current the direction the object was heading in
	 * @return the direction the object should now head in
	 */
	protected int getBounceDirection(int current) {
		switch (current) {
		case Direction.UP:
			return Direction.DOWN;
		case Direction.DOWN:
			return Direction.UP;
		case Direction.LEFT:
			return Direction.RIGHT;
		case Direction.RIGHT:
			return Direction.LEFT;
		default:
			return current;
		}
	}

	// SETTERS AND GETTERS

	/** @return the horizontal position */
	public int getX() {
		return x;
	}

	/** @param x the new horizontal position */
	public void setX(int x) {
		this.x = x;
	}

	/** @return the vertical position */
	public int getY() {
		return y;
	}

	/** @param y the new vertical position */
	public void setY(int y) {
		this.y = y;
	}

	/** @param velocity pixels moved per timer tick */
	public void setVelocity(int velocity) {
		this.velocity = velocity;
	}

	/** @return pixels moved per timer tick */
	public int getVelocity() {
		return velocity;
	}

	/** @return the current direction, one of the {@link Direction} constants */
	public int getDirection() {
		return direction;
	}

	/**
	 * @param direction the new direction, one of the {@link Direction} constants
	 */
	public void setDirection(int direction) {
		this.direction = direction;
	}

	/** @return the image currently being displayed */
	public Icon getCurrentImage() {
		return imageList.get(currentImage);
	}

	/**
	 * Moves the object one step according to its direction and velocity, keeping it
	 * inside the canvas.
	 *
	 * @param c the canvas the object lives on
	 */
	public abstract void move(Canvas c);

	/**
	 * Selects which image to display based on the current direction.
	 */
	public abstract void setImage();

}
