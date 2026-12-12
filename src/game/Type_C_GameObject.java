package game;

import javax.swing.ImageIcon;

/**
 * Type C game object. The player can steer it left and right only. By default
 * it moves left and reverses direction when it nears a border.
 */
public class Type_C_GameObject extends GameObject {

	/**
	 * Creates a Type C object that starts moving left.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_C_GameObject(int x, int y) {
		super(x, y, Direction.LEFT, Direction.LEFT, Direction.RIGHT);

		addImage(Direction.LEFT, new ImageIcon("images/Type_C_Left.png"));
		addImage(Direction.RIGHT, new ImageIcon("images/Type_C_Right.png"));

	}
}
