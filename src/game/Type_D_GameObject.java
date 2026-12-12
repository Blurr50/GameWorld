package game;

import javax.swing.ImageIcon;

/**
 * Type D game object. The player can steer it in all four directions. Its
 * default behavior is to stay still until the player moves it with the arrow
 * keys.
 */
public class Type_D_GameObject extends GameObject {

	/**
	 * Creates a stationary Type D object.
	 *
	 * @param x initial horizontal position
	 * @param y initial vertical position
	 */
	public Type_D_GameObject(int x, int y) {
		super(x, y, Direction.NONE, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT);

		addImage(Direction.UP, new ImageIcon("images/Type_D_Up.png"));
		addImage(Direction.DOWN, new ImageIcon("images/Type_D_Down.png"));
		addImage(Direction.LEFT, new ImageIcon("images/Type_D_Left.png"));
		addImage(Direction.RIGHT, new ImageIcon("images/Type_D_Right.png"));

	}
}
