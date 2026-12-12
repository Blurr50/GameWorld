package game;

import javax.swing.ImageIcon;

/**
 * Type A game object. The player can steer it up and down only. By default it
 * moves down and reverses direction when it nears a border.
 */
public class Type_A_GameObject extends GameObject {

	/**
	 * Creates a Type A object that starts moving down.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_A_GameObject(int x, int y) {
		super(x, y, Direction.DOWN, Direction.UP, Direction.DOWN);

		addImage(Direction.UP, new ImageIcon("images/Type_A_Up.png"));
		addImage(Direction.DOWN, new ImageIcon("images/Type_A_Down.png"));
	}
}
