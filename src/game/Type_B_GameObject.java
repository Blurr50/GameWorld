package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * Type B game object. Can move in all four directions. By default it moves
 * right and, when it nears a border, turns 90 degrees clockwise (as seen on
 * screen) instead of reversing.
 */
public class Type_B_GameObject extends GameObject implements KeyListener {

	/**
	 * Creates a Type B object that starts moving toward the right of the screen.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_B_GameObject(int x, int y) {
		super(x, y);
		setDirection(Direction.LEFT);

		imageList = new LinkedList<Icon>();
		imageList.add(new ImageIcon("images/Type_B_Up.png"));
		imageList.add(new ImageIcon("images/Type_B_Down.png"));
		imageList.add(new ImageIcon("images/Type_B_Left.png"));
		imageList.add(new ImageIcon("images/Type_B_Right.png"));
	}

	/**
	 * Turns 90 degrees clockwise on screen when reaching a border: right becomes
	 * down, down becomes left, left becomes up, and up becomes right.
	 *
	 * @param current the direction the object was heading in
	 * @return the direction after a clockwise quarter turn
	 */
	@Override
	protected int getBounceDirection(int current) {
		switch (current) {
		case Direction.LEFT: // heading right on screen -> down
			return Direction.DOWN;
		case Direction.DOWN: // heading down -> left on screen
			return Direction.RIGHT;
		case Direction.RIGHT: // heading left on screen -> up
			return Direction.UP;
		case Direction.UP: // heading up -> right on screen
			return Direction.LEFT;
		default:
			return current;
		}
	}

	/**
	 * Moves the object in its current direction, clamping it to the canvas.
	 *
	 * @param c the canvas the object lives on
	 */
	public void move(Canvas c) {
		Icon icon = getCurrentImage();

		int iconHeight = icon.getIconHeight();
		int iconWidth = icon.getIconWidth();
		int canvasHeight = (int) c.getSize().getHeight();
		int canvasWidth = (int) c.getSize().getWidth();

		switch (getDirection()) {
		case Direction.UP:
			setY(getY() - getVelocity());
			if (getY() < 0) {
				setY(0);
			}
			break;
		case Direction.DOWN:
			setY(getY() + getVelocity());
			if (getY() + iconHeight > canvasHeight) {
				setY((int) (canvasHeight - iconHeight));
			}
			break;
		case Direction.LEFT:
			setX(getX() + getVelocity());
			if (getX() + iconWidth > canvasWidth) {
				setX((int) (canvasWidth - iconWidth));
			}
			break;
		case Direction.RIGHT:
			setX(getX() - getVelocity());
			if (getX() < 0) {
				setX(0);
			}
			break;
		default:
			break;
		}
	}

	/**
	 * Chooses the up, down, left or right image to match the current direction.
	 */
	public void setImage() {
		switch (getDirection()) {
		case Direction.NONE:
			break;
		case Direction.UP:
			currentImage = 0;
			break;
		case Direction.DOWN:
			currentImage = 1;
			break;
		case Direction.LEFT:
			currentImage = 2;
			break;
		case Direction.RIGHT:
			currentImage = 3;
			break;
		}
	}

	/**
	 * Not used.
	 *
	 * @param e the key event
	 */
	public void keyTyped(KeyEvent e) {
	}

	/**
	 * Stops the object when any key other than TAB is released.
	 *
	 * @param e the key event
	 */
	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() != KeyEvent.VK_TAB) {
			setDirection(Direction.NONE);
		}
	}

	/**
	 * Sets the direction from the arrow keys.
	 *
	 * @param e the key event
	 */
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_UP) {
			setDirection(Direction.UP);
		}
		if (e.getKeyCode() == KeyEvent.VK_DOWN) {
			setDirection(Direction.DOWN);
		}
		if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
			setDirection(Direction.LEFT);
		}
		if (e.getKeyCode() == KeyEvent.VK_LEFT) {
			setDirection(Direction.RIGHT);
		}
	}

}