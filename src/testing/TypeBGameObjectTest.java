package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import game.Canvas;
import game.Direction;
import game.Type_B_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Type_B_GameObject}: moves in all four directions, starts
 * moving right on screen ({@link Direction#LEFT}) and turns 90 degrees
 * clockwise at borders. Tests that call {@code move} need a real
 * {@link Canvas}, so they are skipped on machines without a display.
 */
class TypeBGameObjectTest {

	/** Type B with stub icons, exposing the protected bounce hook. */
	private static class TestB extends Type_B_GameObject {
		TestB(int x, int y) {
			super(x, y);
			TestSupport.replaceImages(imageList);
		}

		Icon image(int index) {
			return imageList.get(index);
		}

		int imageCount() {
			return imageList.size();
		}

		int bounce(int current) {
			return getBounceDirection(current);
		}
	}

	private final JPanel panel = TestSupport.panel(800, 800);
	private Canvas canvas;

	private Canvas canvas() {
		TestSupport.assumeDisplay();
		canvas = new Canvas();
		return canvas;
	}

	@AfterEach
	void tearDown() {
		TestSupport.closeCanvas(canvas);
	}

	// ---------- construction ----------

	@Test
	void startsMovingRightOnScreenWithFourImages() {
		TestB b = new TestB(300, 100);
		assertEquals(Direction.LEFT, b.getDirection()); // LEFT constant moves toward +x
		assertEquals(4, b.imageCount());
	}

	// ---------- move ----------

	@Test
	void movesInEachDirection() {
		Canvas c = canvas();
		TestB b = new TestB(300, 300);
		b.setVelocity(10);

		b.setDirection(Direction.UP);
		b.move(c);
		assertEquals(290, b.getY());

		b.setDirection(Direction.DOWN);
		b.move(c);
		assertEquals(300, b.getY());

		b.setDirection(Direction.LEFT); // toward +x
		b.move(c);
		assertEquals(310, b.getX());

		b.setDirection(Direction.RIGHT); // toward -x
		b.move(c);
		assertEquals(300, b.getX());
	}

	@Test
	void stoppedObjectDoesNotMove() {
		Canvas c = canvas();
		TestB b = new TestB(300, 300);
		b.setVelocity(10);
		b.setDirection(Direction.NONE);
		b.move(c);
		assertEquals(300, b.getX());
		assertEquals(300, b.getY());
	}

	@Test
	void isClampedToEveryEdgeOfTheCanvas() {
		Canvas c = canvas();
		int width = c.getWidth();
		int height = c.getHeight();

		TestB top = new TestB(100, 5);
		top.setVelocity(10);
		top.setDirection(Direction.UP);
		top.move(c);
		assertEquals(0, top.getY());

		TestB bottom = new TestB(100, height - 55);
		bottom.setVelocity(20);
		bottom.setDirection(Direction.DOWN);
		bottom.move(c);
		assertEquals(height - TestSupport.ICON_SIZE, bottom.getY());

		TestB right = new TestB(width - 55, 100);
		right.setVelocity(20);
		right.setDirection(Direction.LEFT);
		right.move(c);
		assertEquals(width - TestSupport.ICON_SIZE, right.getX());

		TestB left = new TestB(5, 100);
		left.setVelocity(10);
		left.setDirection(Direction.RIGHT);
		left.move(c);
		assertEquals(0, left.getX());
	}

	// ---------- setImage ----------

	@Test
	void setImageMatchesTheDirection() {
		TestB b = new TestB(0, 0);
		int[] directions = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };
		for (int i = 0; i < directions.length; i++) {
			b.setDirection(directions[i]);
			b.setImage();
			assertSame(b.image(i), b.getCurrentImage());
		}
	}

	@Test
	void setImageKeepsTheCurrentImageWhenStopped() {
		TestB b = new TestB(0, 0);
		b.setDirection(Direction.RIGHT);
		b.setImage();
		b.setDirection(Direction.NONE);
		b.setImage();
		assertSame(b.image(3), b.getCurrentImage());
	}

	// ---------- keys ----------

	@Test
	void arrowKeysSetTheDirection() {
		TestB b = new TestB(0, 0);
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.DOWN, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.LEFT, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.RIGHT, b.getDirection());
	}

	@Test
	void releasingAnArrowKeyStopsButReleasingTabDoesNot() {
		TestB b = new TestB(0, 0);
		b.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.LEFT, b.getDirection());
		b.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, b.getDirection());
	}

	@Test
	void keyTypedDoesNothing() {
		TestB b = new TestB(0, 0);
		b.keyTyped(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.LEFT, b.getDirection());
	}

	// ---------- 90 degree clockwise turn ----------

	@Test
	void bounceTurnsNinetyDegreesClockwiseOnScreen() {
		TestB b = new TestB(0, 0);
		assertEquals(Direction.DOWN, b.bounce(Direction.LEFT)); // right -> down
		assertEquals(Direction.RIGHT, b.bounce(Direction.DOWN)); // down -> left
		assertEquals(Direction.UP, b.bounce(Direction.RIGHT)); // left -> up
		assertEquals(Direction.LEFT, b.bounce(Direction.UP)); // up -> right
	}

	@Test
	void fourBouncesReturnToTheStartingDirection() {
		TestB b = new TestB(0, 0);
		int d = Direction.LEFT;
		for (int i = 0; i < 4; i++) {
			d = b.bounce(d);
		}
		assertEquals(Direction.LEFT, d);
	}

	@Test
	void bounceLeavesNoneUnchanged() {
		assertEquals(Direction.NONE, new TestB(0, 0).bounce(Direction.NONE));
	}

	@Test
	void turnsDownWhenMovingRightIntoTheRightBorder() {
		TestB b = new TestB(701, 300);
		b.setDirection(Direction.LEFT);
		b.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, b.getDirection());
	}

	@Test
	void turnsLeftOnScreenWhenMovingDownIntoTheBottomBorder() {
		TestB b = new TestB(300, 701);
		b.setDirection(Direction.DOWN);
		b.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, b.getDirection());
	}

	@Test
	void turnsUpWhenMovingLeftOnScreenIntoTheLeftBorder() {
		TestB b = new TestB(49, 300);
		b.setDirection(Direction.RIGHT);
		b.bounceOffBorder(panel);
		assertEquals(Direction.UP, b.getDirection());
	}

	@Test
	void turnsRightOnScreenWhenMovingUpIntoTheTopBorder() {
		TestB b = new TestB(300, 49);
		b.setDirection(Direction.UP);
		b.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, b.getDirection());
	}

	@Test
	void doesNotTurnInTheMiddleOfTheCanvas() {
		TestB b = new TestB(400, 400);
		b.setDirection(Direction.LEFT);
		b.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, b.getDirection());
	}
}
