package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import game.Canvas;
import game.Direction;
import game.Type_C_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Type_C_GameObject}: moves only left and right and starts
 * moving toward the left of the screen ({@link Direction#RIGHT}). Tests that
 * call {@code move} need a real {@link Canvas}, so they are skipped on machines
 * without a display.
 */
class TypeCGameObjectTest {

	/** Type C with its image files replaced by 50x50 stub icons. */
	private static class TestC extends Type_C_GameObject {
		TestC(int x, int y) {
			super(x, y);
			TestSupport.replaceImages(imageList);
		}

		Icon image(int index) {
			return imageList.get(index);
		}

		int imageCount() {
			return imageList.size();
		}
	}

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
	void startsMovingLeftOnScreenWithTwoImages() {
		TestC c = new TestC(400, 400);
		assertEquals(Direction.RIGHT, c.getDirection()); // RIGHT constant moves toward -x
		assertEquals(2, c.imageCount());
	}

	// ---------- move ----------

	@Test
	void movingTowardPositiveXIncreasesX() {
		Canvas canvas = canvas();
		TestC c = new TestC(300, 300);
		c.setVelocity(10);
		c.setDirection(Direction.LEFT);
		c.move(canvas);
		assertEquals(310, c.getX());
		assertEquals(300, c.getY());
	}

	@Test
	void movingTowardNegativeXDecreasesX() {
		Canvas canvas = canvas();
		TestC c = new TestC(300, 300);
		c.setVelocity(10);
		c.setDirection(Direction.RIGHT);
		c.move(canvas);
		assertEquals(290, c.getX());
	}

	@Test
	void cannotMovePastTheLeftEdge() {
		Canvas canvas = canvas();
		TestC c = new TestC(5, 300);
		c.setVelocity(10);
		c.setDirection(Direction.RIGHT);
		c.move(canvas);
		assertEquals(0, c.getX());
	}

	@Test
	void cannotMovePastTheRightEdge() {
		Canvas canvas = canvas();
		int width = canvas.getWidth();
		TestC c = new TestC(width - 55, 300);
		c.setVelocity(20);
		c.setDirection(Direction.LEFT);
		c.move(canvas);
		assertEquals(width - TestSupport.ICON_SIZE, c.getX());
	}

	@Test
	void verticalAndNoneDirectionsDoNotMoveTheObject() {
		Canvas canvas = canvas();
		TestC c = new TestC(300, 300);
		c.setVelocity(10);
		int[] directions = { Direction.NONE, Direction.UP, Direction.DOWN };
		for (int d : directions) {
			c.setDirection(d);
			c.move(canvas);
			assertEquals(300, c.getX());
			assertEquals(300, c.getY());
		}
	}

	// ---------- setImage ----------

	@Test
	void setImageMatchesTheDirection() {
		TestC c = new TestC(0, 0);
		c.setDirection(Direction.LEFT);
		c.setImage();
		assertSame(c.image(0), c.getCurrentImage());
		c.setDirection(Direction.RIGHT);
		c.setImage();
		assertSame(c.image(1), c.getCurrentImage());
	}

	@Test
	void setImageKeepsTheCurrentImageWhenStopped() {
		TestC c = new TestC(0, 0);
		c.setDirection(Direction.RIGHT);
		c.setImage();
		c.setDirection(Direction.NONE);
		c.setImage();
		assertSame(c.image(1), c.getCurrentImage());
	}

	// ---------- keys ----------

	@Test
	void leftAndRightArrowsSetTheDirection() {
		TestC c = new TestC(0, 0);
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.LEFT, c.getDirection());
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.RIGHT, c.getDirection());
	}

	@Test
	void upAndDownArrowsAreIgnored() {
		TestC c = new TestC(0, 0);
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		c.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.RIGHT, c.getDirection());
	}

	@Test
	void releasingAnArrowKeyStopsButReleasingTabDoesNot() {
		TestC c = new TestC(0, 0);
		c.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.RIGHT, c.getDirection());
		c.keyReleased(TestSupport.released(KeyEvent.VK_LEFT));
		assertEquals(Direction.NONE, c.getDirection());
	}

	@Test
	void keyTypedDoesNothing() {
		TestC c = new TestC(0, 0);
		c.keyTyped(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.RIGHT, c.getDirection());
	}

	// ---------- border behavior (default: reverse) ----------

	@Test
	void reversesWhenItNearsTheLeftBorder() {
		TestC c = new TestC(49, 300);
		c.setDirection(Direction.RIGHT);
		c.bounceOffBorder(TestSupport.panel(800, 800));
		assertEquals(Direction.LEFT, c.getDirection());
	}

	@Test
	void reversesWhenItNearsTheRightBorder() {
		TestC c = new TestC(701, 300);
		c.setDirection(Direction.LEFT);
		c.bounceOffBorder(TestSupport.panel(800, 800));
		assertEquals(Direction.RIGHT, c.getDirection());
	}
}
