package game;

import javax.swing.ImageIcon;

/**
 * Type B game object. The player can steer it in all four directions. By
 * default it moves right and, when it nears a border, turns 90 degrees
 * clockwise (as seen on screen) instead of reversing.
 */
public class Type_B_GameObject extends GameObject {

	/**
	 * Creates a Type B object that starts moving right.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_B_GameObject(int x, int y) {
		super(x, y, Direction.RIGHT, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);

		addImage(Direction.UP, new ImageIcon("images/Type_B_Up.png"));
		addImage(Direction.DOWN, new ImageIcon("images/Type_B_Down.png"));
		addImage(Direction.LEFT, new ImageIcon("images/Type_B_Left.png"));
		addImage(Direction.RIGHT, new ImageIcon("images/Type_B_Right.png"));
	}

	/**
	 * Turns 90 degrees clockwise on screen when reaching a border: right becomes
	 * down, down becomes left, left becomes up, and up becomes right.
	 *
	 * @param current the direction the object was heading in
	 * @return the direction after a clockwise quarter turn
	 */
	@Override
	protected Direction getBounceDirection(Direction current) {
		return current.clockwise();
	}
}
