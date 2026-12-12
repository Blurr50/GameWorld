package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Direction;
import game.Type_B_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link Type_B_GameObject}: steered in all four directions, starts
 * moving right, and turns 90 degrees clockwise at borders.
 */
class TypeBGameObjectTest {

	/**
	 * Type B with its image files replaced by 50x50 stub icons, exposing the bounce
	 * hook.
	 */
	private static class TestB extends Type_B_GameObject {
		TestB(int x, int y) {
			super(x, y);
			for (Direction d : TestSupport.ALL_DIRECTIONS) {
				addImage(d, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
			}
		}

		Direction bounce(Direction current) {
			return getBounceDirection(current);
		}
	}

	private final JPanel panel = TestSupport.panel(800, 800);

	@Test
	void startsMovingRight() {
		TestB b = new TestB(300, 100);
		assertEquals(Direction.RIGHT, b.getDirection());
		assertEquals(Direction.RIGHT, b.getDefaultDirection());
	}

	@Test
	void canBeSteeredInEveryDirectionAndHasAnImageForEach() {
		TestB b = new TestB(0, 0);
		for (Direction d : TestSupport.ALL_DIRECTIONS) {
			assertTrue(b.isAllowed(d));
			assertNotNull(b.getImage(d));
		}
	}

	@Test
	void movesInEachDirection() {
		TestB b = new TestB(300, 300);
		b.setVelocity(10);

		b.setDirection(Direction.UP);
		b.move(panel);
		assertEquals(290, b.getY());
		b.setDirection(Direction.DOWN);
		b.move(panel);
		assertEquals(300, b.getY());
		b.setDirection(Direction.LEFT);
		b.move(panel);
		assertEquals(290, b.getX());
		b.setDirection(Direction.RIGHT);
		b.move(panel);
		assertEquals(300, b.getX());
	}

	@Test
	void isStoppedAtEveryEdgeOfTheCanvas() {
		TestB top = new TestB(100, 5);
		top.setVelocity(10);
		top.setDirection(Direction.UP);
		top.move(panel);
		assertEquals(0, top.getY());

		TestB bottom = new TestB(100, 745);
		bottom.setVelocity(10);
		bottom.setDirection(Direction.DOWN);
		bottom.move(panel);
		assertEquals(750, bottom.getY());

		TestB left = new TestB(5, 100);
		left.setVelocity(10);
		left.setDirection(Direction.LEFT);
		left.move(panel);
		assertEquals(0, left.getX());

		TestB right = new TestB(745, 100);
		right.setVelocity(10);
		right.move(panel); // default direction is right
		assertEquals(750, right.getX());
	}

	@Test
	void setImageMatchesTheDirection() {
		TestB b = new TestB(0, 0);
		for (Direction d : TestSupport.ALL_DIRECTIONS) {
			b.setDirection(d);
			b.setImage();
			assertSame(b.getImage(d), b.getCurrentImage());
		}
	}

	@Test
	void arrowKeysSteerIt() {
		TestB b = new TestB(0, 0);
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.DOWN, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.LEFT, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.RIGHT, b.getDirection());
	}

	@Test
	void releasingAnArrowStopsButReleasingTabDoesNot() {
		TestB b = new TestB(0, 0);
		b.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.RIGHT, b.getDirection());
		b.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		b.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, b.getDirection());
	}

	// ---------- 90 degree clockwise turn ----------

	@Test
	void bounceTurnsNinetyDegreesClockwiseOnScreen() {
		TestB b = new TestB(0, 0);
		assertEquals(Direction.DOWN, b.bounce(Direction.RIGHT));
		assertEquals(Direction.LEFT, b.bounce(Direction.DOWN));
		assertEquals(Direction.UP, b.bounce(Direction.LEFT));
		assertEquals(Direction.RIGHT, b.bounce(Direction.UP));
	}

	@Test
	void bounceLeavesNoneUnchanged() {
		assertEquals(Direction.NONE, new TestB(0, 0).bounce(Direction.NONE));
	}

	@Test
	void turnsDownWhenMovingRightIntoTheRightBorder() {
		TestB b = new TestB(701, 300);
		b.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, b.getDirection());
	}

	@Test
	void turnsLeftWhenMovingDownIntoTheBottomBorder() {
		TestB b = new TestB(300, 701);
		b.setDirection(Direction.DOWN);
		b.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, b.getDirection());
	}

	@Test
	void turnsUpWhenMovingLeftIntoTheLeftBorder() {
		TestB b = new TestB(49, 300);
		b.setDirection(Direction.LEFT);
		b.bounceOffBorder(panel);
		assertEquals(Direction.UP, b.getDirection());
	}

	@Test
	void turnsRightWhenMovingUpIntoTheTopBorder() {
		TestB b = new TestB(300, 49);
		b.setDirection(Direction.UP);
		b.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, b.getDirection());
	}

	@Test
	void doesNotTurnInTheMiddleOfTheCanvas() {
		TestB b = new TestB(400, 400);
		b.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, b.getDirection());
	}

	@Test
	void travelsAroundTheCanvasInALoop() {
		TestB b = new TestB(100, 100);
		b.setVelocity(25);
		Direction[] seen = new Direction[5];
		int found = 0;
		Direction last = null;
		for (int tick = 0; tick < 500 && found < 5; tick++) {
			b.move(panel);
			b.bounceOffBorder(panel);
			if (b.getDirection() != last) {
				last = b.getDirection();
				seen[found++] = last;
			}
		}
		assertEquals(Direction.RIGHT, seen[0]);
		assertEquals(Direction.DOWN, seen[1]);
		assertEquals(Direction.LEFT, seen[2]);
		assertEquals(Direction.UP, seen[3]);
		assertEquals(Direction.RIGHT, seen[4]);
	}
}
