package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * Type C game object. Moves only left and right. By default it moves toward the
 * left of the screen and reverses direction when it nears a border.
 */
public class Type_C_GameObject extends GameObject implements KeyListener {

	/**
	 * Creates a Type C object that starts moving toward the left of the screen.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_C_GameObject(int x, int y) {
		super(x, y);
		setDirection(Direction.RIGHT);

		imageList = new LinkedList<Icon>();
		imageList.add(new ImageIcon("images/Type_C_Left.png"));
		imageList.add(new ImageIcon("images/Type_C_Right.png"));
	}

	/**
	 * Moves the object left or right by its velocity, clamping it to the canvas.
	 *
	 * @param c the canvas the object lives on
	 */
	public void move(Canvas c) {
		Icon icon = getCurrentImage();

		int iconWidth = icon.getIconWidth();
		int canvasWidth = (int) c.getSize().getWidth();

		switch (getDirection()) {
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
	 * Chooses the left or right image to match the current direction.
	 */
	public void setImage() {
		switch (getDirection()) {
		case Direction.NONE:
			break;
		case Direction.LEFT:
			currentImage = 0;
			break;
		case Direction.RIGHT:
			currentImage = 1;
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
	 * Sets the direction from the LEFT and RIGHT arrow keys.
	 *
	 * @param e the key event
	 */
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
			setDirection(Direction.LEFT);
		}
		if (e.getKeyCode() == KeyEvent.VK_LEFT) {
			setDirection(Direction.RIGHT);
		}
	}

}
