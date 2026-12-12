package game;

/**
 * Entry point. Creates the {@link Canvas} and adds one object of each type: a
 * player-controllable Type D object and computer objects of Types A, B and C.
 */
public class MyMain {

	/**
	 * Starts the application.
	 *
	 * @param args command-line arguments (unused)
	 */
	public static void main(String[] args) {

		// TASK 1: CREATE A CANVAS FOR ANIMATION
		Canvas canvas = new Canvas();
		canvas.requestFocus();

		// TASK 2: ADD A USER GAME OBJECT OF TYPE D
		// (no addKeyListener needed: Canvas forwards keys to the selected object)
		Type_D_GameObject user = new Type_D_GameObject(200, 200);
		user.setVelocity(10);
		canvas.addGameObject(user);

		// TASK 3: ADD COMPUTER GAME OBJECTS OF TYPE A, B, C
		Type_A_GameObject computerA = new Type_A_GameObject(100, 100);
		computerA.setVelocity(10);
		canvas.addGameObject(computerA);

		Type_B_GameObject computerB = new Type_B_GameObject(300, 100);
		computerB.setVelocity(10);
		canvas.addGameObject(computerB);

		Type_C_GameObject computerC = new Type_C_GameObject(400, 400);
		computerC.setVelocity(10);
		canvas.addGameObject(computerC);
	}

}
