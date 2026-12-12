package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Direction;
import game.Type_A_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link Type_A_GameObject}: steered up and down only, starts moving
 * down.
 */
class TypeAGameObjectTest {

	/** Type A with its image files replaced by 50x50 stub icons. */
	private static class TestA extends Type_A_GameObject {
		TestA(int x, int y) {
			super(x, y);
			addImage(Direction.UP, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
			addImage(Direction.DOWN, new StubIcon(TestSupport.ICON_SIZE, TestSupport.ICON_SIZE));
		}
	}

	private final JPanel panel = TestSupport.panel(800, 800);

	@Test
	void startsMovingDown() {
		TestA a = new TestA(100, 100);
		assertEquals(Direction.DOWN, a.getDirection());
		assertEquals(Direction.DOWN, a.getDefaultDirection());
		assertEquals(100, a.getX());
		assertEquals(100, a.getY());
	}

	@Test
	void canOnlyBeSteeredUpAndDown() {
		TestA a = new TestA(0, 0);
		assertTrue(a.isAllowed(Direction.UP));
		assertTrue(a.isAllowed(Direction.DOWN));
		assertFalse(a.isAllowed(Direction.LEFT));
		assertFalse(a.isAllowed(Direction.RIGHT));
	}

	@Test
	void hasAnImageForUpAndDownOnly() {
		TestA a = new TestA(0, 0);
		assertNotNull(a.getImage(Direction.UP));
		assertNotNull(a.getImage(Direction.DOWN));
		assertNull(a.getImage(Direction.LEFT));
		assertNull(a.getImage(Direction.RIGHT));
	}

	@Test
	void movesDownAndUpByTheVelocity() {
		TestA a = new TestA(100, 100);
		a.setVelocity(10);
		a.move(panel);
		assertEquals(110, a.getY());
		a.setDirection(Direction.UP);
		a.move(panel);
		assertEquals(100, a.getY());
		assertEquals(100, a.getX());
	}

	@Test
	void cannotLeaveTheTopOrBottomOfTheCanvas() {
		TestA top = new TestA(100, 5);
		top.setVelocity(10);
		top.setDirection(Direction.UP);
		top.move(panel);
		assertEquals(0, top.getY());

		TestA bottom = new TestA(100, 745);
		bottom.setVelocity(10);
		bottom.move(panel);
		assertEquals(750, bottom.getY());
	}

	@Test
	void setImageMatchesTheDirection() {
		TestA a = new TestA(0, 0);
		a.setDirection(Direction.UP);
		a.setImage();
		assertSame(a.getImage(Direction.UP), a.getCurrentImage());
		a.setDirection(Direction.DOWN);
		a.setImage();
		assertSame(a.getImage(Direction.DOWN), a.getCurrentImage());
	}

	@Test
	void upAndDownArrowsSteerIt() {
		TestA a = new TestA(0, 0);
		a.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, a.getDirection());
		a.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.DOWN, a.getDirection());
	}

	@Test
	void leftAndRightArrowsAreIgnored() {
		TestA a = new TestA(0, 0);
		a.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		a.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.DOWN, a.getDirection());
	}

	@Test
	void releasingTheHeldArrowStopsIt() {
		TestA a = new TestA(0, 0);
		a.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		a.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void releasingTabDoesNotStopIt() {
		TestA a = new TestA(0, 0);
		a.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.DOWN, a.getDirection());
	}

	@Test
	void reversesAtTheTopAndBottomBorders() {
		TestA nearBottom = new TestA(100, 701);
		nearBottom.bounceOffBorder(panel);
		assertEquals(Direction.UP, nearBottom.getDirection());

		TestA nearTop = new TestA(100, 49);
		nearTop.setDirection(Direction.UP);
		nearTop.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, nearTop.getDirection());
	}
}
