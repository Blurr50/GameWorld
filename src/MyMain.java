public class MyMain {

	public static void main(String[] args) {

		// TASK 1: CREATE A CANVAS FOR ANIMATION
		Canvas canvas = new Canvas();
		canvas.requestFocus();
		
		//TASK 2:  ADD A USER GAME OBJECT OF TYPE D
		Type_D_GameObject user = new Type_D_GameObject(200, 200);
		user.setVelocity(10);
		canvas.addKeyListener(user);
		canvas.addGameObject(user);

		//TASK 3:  ADD A COMPUTER GAME OBJECT OF TYPE A, B, C
		Type_A_GameObject computerA = new Type_A_GameObject(100, 100);
		computerA.setVelocity(5);
		canvas.addGameObject(computerA);
		
		Type_B_GameObject computerB = new Type_B_GameObject(300, 100);
		computerB.setVelocity(5);
		canvas.addGameObject(computerB);
		
		Type_C_GameObject computerC = new Type_C_GameObject(400, 400);
		computerC.setVelocity(5);
		canvas.addGameObject(computerC);
	}

}

