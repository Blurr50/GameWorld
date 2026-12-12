package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * Type A game object. Moves only up and down. By default it moves down and
 * reverses direction when it nears a border.
 */
public class Type_A_GameObject extends GameObject implements KeyListener {

	/**
	 * Creates a Type A object that starts moving down.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_A_GameObject(int x, int y) {
		super(x, y);
		setDirection(Direction.DOWN);

		imageList = new LinkedList<Icon>();
		imageList.add(new ImageIcon("images/Type_A_Up.png"));
		imageList.add(new ImageIcon("images/Type_A_Down.png"));
	}

	/**
	 * Moves the object up or down by its velocity, clamping it to the canvas.
	 *
	 * @param c the canvas the object lives on
	 */
	public void move(Canvas c) {
		Icon icon = getCurrentImage();

		int iconHeight = icon.getIconHeight();
		int canvasHeight = (int) c.getSize().getHeight();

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
		default:
			break;
		}
	}

	/**
	 * Chooses the up or down image to match the current direction.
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
	 * Sets the direction from the UP and DOWN arrow keys.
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
	}

}
