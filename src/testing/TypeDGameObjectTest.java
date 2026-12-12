package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Direction;
import game.Type_D_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link Type_D_GameObject}: steered in all four directions, starts
 * stationary.
 */
class TypeDGameObjectTest {

	/** Type D with its image files replaced by 50x50 stub icons. */
	private static class TestD extends Type_D_GameObject {
		TestD(int x, int y) {
			super(x, y);
			for (Direction d : TestSupport.ALL_DIRECTIONS) {
				addImage(d, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
			}
		}
	}

	private final JPanel panel = TestSupport.panel(800, 800);

	@Test
	void startsStationary() {
		TestD d = new TestD(200, 200);
		assertEquals(Direction.NONE, d.getDirection());
		assertEquals(Direction.NONE, d.getDefaultDirection());
		assertEquals(200, d.getX());
		assertEquals(200, d.getY());
	}

	@Test
	void canBeSteeredInEveryDirectionAndHasAnImageForEach() {
		TestD d = new TestD(0, 0);
		for (Direction dir : TestSupport.ALL_DIRECTIONS) {
			assertTrue(d.isAllowed(dir));
			assertNotNull(d.getImage(dir));
		}
	}

	@Test
	void stationaryObjectDoesNotMove() {
		TestD d = new TestD(300, 300);
		d.setVelocity(10);
		d.move(panel);
		assertEquals(300, d.getX());
		assertEquals(300, d.getY());
	}

	@Test
	void movesInEachDirection() {
		TestD d = new TestD(300, 300);
		d.setVelocity(10);

		d.setDirection(Direction.UP);
		d.move(panel);
		assertEquals(290, d.getY());
		d.setDirection(Direction.DOWN);
		d.move(panel);
		assertEquals(300, d.getY());
		d.setDirection(Direction.LEFT);
		d.move(panel);
		assertEquals(290, d.getX());
		d.setDirection(Direction.RIGHT);
		d.move(panel);
		assertEquals(300, d.getX());
	}

	@Test
	void isStoppedAtEveryEdgeOfTheCanvas() {
		TestD top = new TestD(100, 5);
		top.setVelocity(10);
		top.setDirection(Direction.UP);
		top.move(panel);
		assertEquals(0, top.getY());

		TestD bottom = new TestD(100, 745);
		bottom.setVelocity(10);
		bottom.setDirection(Direction.DOWN);
		bottom.move(panel);
		assertEquals(750, bottom.getY());

		TestD left = new TestD(5, 100);
		left.setVelocity(10);
		left.setDirection(Direction.LEFT);
		left.move(panel);
		assertEquals(0, left.getX());

		TestD right = new TestD(745, 100);
		right.setVelocity(10);
		right.setDirection(Direction.RIGHT);
		right.move(panel);
		assertEquals(750, right.getX());
	}

	@Test
	void setImageMatchesTheDirection() {
		TestD d = new TestD(0, 0);
		for (Direction dir : TestSupport.ALL_DIRECTIONS) {
			d.setDirection(dir);
			d.setImage();
			assertSame(d.getImage(dir), d.getCurrentImage());
		}
	}

	@Test
	void arrowKeysSteerIt() {
		TestD d = new TestD(0, 0);
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.DOWN, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.LEFT, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.RIGHT, d.getDirection());
	}

	@Test
	void otherKeysDoNotChangeTheDirection() {
		TestD d = new TestD(0, 0);
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_A));
		assertEquals(Direction.NONE, d.getDirection());
	}

	@Test
	void releasingAnArrowStopsButReleasingTabDoesNot() {
		TestD d = new TestD(0, 0);
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		d.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.UP, d.getDirection());
		d.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, d.getDirection());
	}

	@Test
	void reversesWhenItNearsAnyBorder() {
		TestD up = new TestD(300, 49);
		up.setDirection(Direction.UP);
		up.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, up.getDirection());

		TestD down = new TestD(300, 701);
		down.setDirection(Direction.DOWN);
		down.bounceOffBorder(panel);
		assertEquals(Direction.UP, down.getDirection());

		TestD left = new TestD(49, 300);
		left.setDirection(Direction.LEFT);
		left.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, left.getDirection());

		TestD right = new TestD(701, 300);
		right.setDirection(Direction.RIGHT);
		right.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, right.getDirection());
	}
}
