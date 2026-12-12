package game;

import javax.swing.SwingUtilities;

/**
 * Entry point. Creates the {@link Canvas}, adds one object of each type (a Type
 * D object the player controls first, then computer objects of Types A, B and
 * C) and opens the window. Everything is created on the Swing event thread.
 */
public class MyMain {

	/**
	 * Starts the application.
	 *
	 * @param args command-line arguments (unused)
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				createAndShowGame();
			}
		});
	}

	/** Builds the canvas, its objects and the window, then starts the game. */
	private static void createAndShowGame() {
		Canvas canvas = new Canvas();

		// The first object added is the one the player controls at the start.
		Type_D_GameObject user = new Type_D_GameObject(200, 200);
		user.setVelocity(10);
		canvas.addGameObject(user);

		Type_A_GameObject computerA = new Type_A_GameObject(100, 100);
		computerA.setVelocity(10);
		canvas.addGameObject(computerA);

		Type_B_GameObject computerB = new Type_B_GameObject(300, 100);
		computerB.setVelocity(10);
		canvas.addGameObject(computerB);

		Type_C_GameObject computerC = new Type_C_GameObject(400, 400);
		computerC.setVelocity(10);
		canvas.addGameObject(computerC);

		new GameWindow(canvas).start();
	}

}
