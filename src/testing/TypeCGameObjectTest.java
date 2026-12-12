package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Direction;
import game.Type_C_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link Type_C_GameObject}: steered left and right only, starts
 * moving left.
 */
class TypeCGameObjectTest {

	/** Type C with its image files replaced by 50x50 stub icons. */
	private static class TestC extends Type_C_GameObject {
		TestC(int x, int y) {
			super(x, y);
			addImage(Direction.LEFT, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
			addImage(Direction.RIGHT, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
		}
	}

	private final JPanel panel = TestSupport.panel(800, 800);

	@Test
	void startsMovingLeft() {
		TestC c = new TestC(400, 400);
		assertEquals(Direction.LEFT, c.getDirection());
		assertEquals(Direction.LEFT, c.getDefaultDirection());
	}

	@Test
	void canOnlyBeSteeredLeftAndRight() {
		TestC c = new TestC(0, 0);
		assertTrue(c.isAllowed(Direction.LEFT));
		assertTrue(c.isAllowed(Direction.RIGHT));
		assertFalse(c.isAllowed(Direction.UP));
		assertFalse(c.isAllowed(Direction.DOWN));
	}

	@Test
	void hasAnImageForLeftAndRightOnly() {
		TestC c = new TestC(0, 0);
		assertNotNull(c.getImage(Direction.LEFT));
		assertNotNull(c.getImage(Direction.RIGHT));
		assertNull(c.getImage(Direction.UP));
		assertNull(c.getImage(Direction.DOWN));
	}

	@Test
	void movesLeftAndRightByTheVelocity() {
		TestC c = new TestC(300, 300);
		c.setVelocity(10);
		c.move(panel);
		assertEquals(290, c.getX());
		c.setDirection(Direction.RIGHT);
		c.move(panel);
		assertEquals(300, c.getX());
		assertEquals(300, c.getY());
	}

	@Test
	void cannotLeaveTheLeftOrRightOfTheCanvas() {
		TestC left = new TestC(5, 300);
		left.setVelocity(10);
		left.move(panel);
		assertEquals(0, left.getX());

		TestC right = new TestC(745, 300);
		right.setVelocity(10);
		right.setDirection(Direction.RIGHT);
		right.move(panel);
		assertEquals(750, right.getX());
	}

	@Test
	void setImageMatchesTheDirection() {
		TestC c = new TestC(0, 0);
		c.setDirection(Direction.RIGHT);
		c.setImage();
		assertSame(c.getImage(Direction.RIGHT), c.getCurrentImage());
		c.setDirection(Direction.LEFT);
		c.setImage();
		assertSame(c.getImage(Direction.LEFT), c.getCurrentImage());
	}

	@Test
	void leftAndRightArrowsSteerIt() {
		TestC c = new TestC(0, 0);
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.RIGHT, c.getDirection());
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.LEFT, c.getDirection());
	}

	@Test
	void upAndDownArrowsAreIgnored() {
		TestC c = new TestC(0, 0);
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.LEFT, c.getDirection());
	}

	@Test
	void releasingTheHeldArrowStopsItButReleasingTabDoesNot() {
		TestC c = new TestC(0, 0);
		c.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.LEFT, c.getDirection());
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		c.keyReleased(TestSupport.released(KeyEvent.VK_RIGHT));
		assertEquals(Direction.NONE, c.getDirection());
	}

	@Test
	void reversesAtTheLeftAndRightBorders() {
		TestC nearLeft = new TestC(49, 300);
		nearLeft.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, nearLeft.getDirection());

		TestC nearRight = new TestC(701, 300);
		nearRight.setDirection(Direction.RIGHT);
		nearRight.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, nearRight.getDirection());
	}
}
