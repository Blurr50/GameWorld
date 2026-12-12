package game;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.Icon;

/**
 * Base class for everything that appears on the {@link Canvas}.
 * <p>
 * A game object has a location, a velocity, a {@link Direction}, one image per
 * direction, and a set of directions the player may steer it in. All of the
 * movement, image selection and arrow-key handling lives here, so a concrete
 * type only has to say <em>which</em> directions it allows, which image goes
 * with each direction, and where it starts (see {@link Type_A_GameObject}).
 * <p>
 * Arrow keys are tracked while held: if two arrows are held and the newer one
 * is released, the object goes back to the older one; it stops only when no
 * allowed arrow is held any more.
 */
public abstract class GameObject implements KeyListener {

	/** Objects turn around when they get this many pixels from an edge. */
	public static final int BORDER_MARGIN = 50;

	/** Horizontal position of the object's top-left corner, in pixels. */
	private int x;

	/** Vertical position of the object's top-left corner, in pixels. */
	private int y;

	/** Number of pixels the object moves per timer tick. */
	private int velocity;

	/** The direction the object is currently moving in. */
	private Direction direction;

	/** The direction the object moves in when the player is not controlling it. */
	private final Direction defaultDirection;

	/** The directions the player is allowed to steer this object in. */
	private final Set<Direction> allowedDirections = EnumSet.noneOf(Direction.class);

	/** The image shown for each direction. */
	private final Map<Direction, Icon> images = new EnumMap<Direction, Icon>(Direction.class);

	/** Allowed arrow keys that are currently held down, oldest first. */
	private final List<Direction> heldKeys = new ArrayList<Direction>();

	/** The image currently displayed. */
	private Icon currentImage;

	/**
	 * Creates a stationary game object (velocity 0).
	 *
	 * @param x                 initial horizontal position
	 * @param y                 initial vertical position
	 * @param defaultDirection  the starting direction, which is also the direction
	 *                          the object returns to when the player stops
	 *                          controlling it
	 * @param allowedDirections the directions the player can steer it in
	 */
	protected GameObject(int x, int y, Direction defaultDirection, Direction... allowedDirections) {
		this.x = x;
		this.y = y;
		this.velocity = 0;
		this.direction = defaultDirection;
		this.defaultDirection = defaultDirection;
		for (Direction d : allowedDirections) {
			this.allowedDirections.add(d);
		}
	}

	// ---------- images ----------

	/**
	 * Sets the image shown while moving in the given direction. The first image
	 * added is shown until {@link #setImage()} picks another. Replacing the image
	 * that is currently displayed updates the display as well.
	 *
	 * @param direction the direction the image belongs to
	 * @param icon      the image
	 */
	protected final void addImage(Direction direction, Icon icon) {
		Icon replaced = images.put(direction, icon);
		if (currentImage == null || currentImage == replaced) {
			currentImage = icon;
		}
	}

	/**
	 * @param direction a direction
	 * @return the image used for that direction, or {@code null} if there is none
	 */
	public Icon getImage(Direction direction) {
		return images.get(direction);
	}

	/** @return the image currently being displayed */
	public Icon getCurrentImage() {
		return currentImage;
	}

	/**
	 * Selects the image for the current direction. If the object is stopped (or has
	 * no image for the direction) the previous image stays.
	 */
	public void setImage() {
		Icon icon = images.get(direction);
		if (icon != null) {
			currentImage = icon;
		}
	}

	/**
	 * Draws the current image at this object's location.
	 *
	 * @param c the component being painted on
	 * @param g the graphics context to draw with
	 */
	public void draw(Component c, Graphics g) {
		currentImage.paintIcon(c, g, x, y);
	}

	// ---------- movement ----------

	/**
	 * Moves the object one step in its current direction. The object is stopped at
	 * the edge of the given component rather than leaving it.
	 *
	 * @param bounds the component whose size defines the playing area
	 */
	public void move(Component bounds) {
		int width = currentImage == null ? 0 : currentImage.getIconWidth();
		int height = currentImage == null ? 0 : currentImage.getIconHeight();

		if (direction.getDx() != 0) {
			x += direction.getDx() * velocity;
			if (x + width > bounds.getWidth()) {
				x = bounds.getWidth() - width;
			}
			if (x < 0) {
				x = 0;
			}
		}
		if (direction.getDy() != 0) {
			y += direction.getDy() * velocity;
			if (y + height > bounds.getHeight()) {
				y = bounds.getHeight() - height;
			}
			if (y < 0) {
				y = 0;
			}
		}
	}

	/**
	 * Changes direction if the object is within {@link #BORDER_MARGIN} pixels of an
	 * edge <em>and</em> is heading toward that edge. Only reacting when heading
	 * toward the edge stops the object from flip-flopping every tick while it is
	 * still inside the margin. The new direction comes from
	 * {@link #getBounceDirection(Direction)}.
	 *
	 * @param c the component whose size defines the borders
	 */
	public void bounceOffBorder(Component c) {
		int width = currentImage == null ? 0 : currentImage.getIconWidth();
		int height = currentImage == null ? 0 : currentImage.getIconHeight();
		boolean nearEdge = false;

		switch (direction) {
		case UP:
			nearEdge = y < BORDER_MARGIN;
			break;
		case DOWN:
			nearEdge = y + height > c.getHeight() - BORDER_MARGIN;
			break;
		case LEFT:
			nearEdge = x < BORDER_MARGIN;
			break;
		case RIGHT:
			nearEdge = x + width > c.getWidth() - BORDER_MARGIN;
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
	protected Direction getBounceDirection(Direction current) {
		return current.opposite();
	}

	// ---------- direction control ----------

	/**
	 * Puts the object back to its default direction and forgets any held arrow
	 * keys. Called when the player switches control to another object.
	 */
	public void resetToDefaultDirection() {
		direction = defaultDirection;
		heldKeys.clear();
	}

	/**
	 * Stops the object and forgets any held arrow keys. Called when the player
	 * takes control of the object.
	 */
	public void stop() {
		direction = Direction.NONE;
		heldKeys.clear();
	}

	/**
	 * @param d a direction
	 * @return true if the player may steer this object in that direction
	 */
	public boolean isAllowed(Direction d) {
		return allowedDirections.contains(d);
	}

	/**
	 * @return the direction this object moves in when the player is not controlling
	 *         it
	 */
	public Direction getDefaultDirection() {
		return defaultDirection;
	}

	// ---------- keyboard ----------

	/**
	 * Not used.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyTyped(KeyEvent e) {
	}

	/**
	 * Starts moving in the direction of an allowed arrow key. Other keys, and
	 * arrows this object may not use, are ignored. Auto-repeat of a held key is
	 * harmless.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyPressed(KeyEvent e) {
		Direction pressed = Direction.fromKeyCode(e.getKeyCode());
		if (pressed == null || !isAllowed(pressed)) {
			return;
		}
		heldKeys.remove(pressed);
		heldKeys.add(pressed);
		direction = pressed;
	}

	/**
	 * Handles an arrow key being released. If another allowed arrow is still held
	 * the object heads that way (the most recently pressed one); otherwise it
	 * stops. Releases of keys that were never pressed on this object, and of
	 * non-arrow keys, are ignored.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyReleased(KeyEvent e) {
		Direction released = Direction.fromKeyCode(e.getKeyCode());
		if (released == null || !heldKeys.remove(released)) {
			return;
		}
		direction = heldKeys.isEmpty() ? Direction.NONE : heldKeys.get(heldKeys.size() - 1);
	}

	// ---------- setters and getters ----------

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

	/** @return the direction the object is currently moving in */
	public Direction getDirection() {
		return direction;
	}

	/**
	 * Sets the current direction directly. This is not limited to the allowed
	 * directions; only keyboard input is.
	 *
	 * @param direction the new direction
	 */
	public void setDirection(Direction direction) {
		this.direction = direction;
	}
}
