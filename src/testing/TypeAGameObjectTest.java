package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import game.Canvas;
import game.Direction;
import game.Type_A_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Type_A_GameObject}: moves only up and down, starts moving
 * down. Tests that call {@code move} need a real {@link Canvas}, so they are
 * skipped on machines without a display.
 */
class TypeAGameObjectTest {

	/** Type A with its image files replaced by 50x50 stub icons. */
	private static class TestA extends Type_A_GameObject {
		TestA(int x, int y) {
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
	void startsMovingDownWithUpAndDownImages() {
		TestA a = new TestA(100, 100);
		assertEquals(Direction.DOWN, a.getDirection());
		assertEquals(2, a.imageCount());
		assertEquals(100, a.getX());
		assertEquals(100, a.getY());
	}

	// ---------- move ----------

	@Test
	void movingDownIncreasesYByTheVelocity() {
		Canvas c = canvas();
		TestA a = new TestA(100, 100);
		a.setVelocity(10);
		a.setDirection(Direction.DOWN);
		a.move(c);
		assertEquals(110, a.getY());
		assertEquals(100, a.getX());
	}

	@Test
	void movingUpDecreasesYByTheVelocity() {
		Canvas c = canvas();
		TestA a = new TestA(100, 100);
		a.setVelocity(10);
		a.setDirection(Direction.UP);
		a.move(c);
		assertEquals(90, a.getY());
	}

	@Test
	void cannotMoveAboveTheTopOfTheCanvas() {
		Canvas c = canvas();
		TestA a = new TestA(100, 5);
		a.setVelocity(10);
		a.setDirection(Direction.UP);
		a.move(c);
		assertEquals(0, a.getY());
	}

	@Test
	void cannotMoveBelowTheBottomOfTheCanvas() {
		Canvas c = canvas();
		int height = c.getHeight();
		TestA a = new TestA(100, height - 55);
		a.setVelocity(20);
		a.setDirection(Direction.DOWN);
		a.move(c);
		assertEquals(height - TestSupport.ICON_SIZE, a.getY());
	}

	@Test
	void horizontalAndNoneDirectionsDoNotMoveTheObject() {
		Canvas c = canvas();
		TestA a = new TestA(100, 100);
		a.setVelocity(10);
		int[] directions = { Direction.NONE, Direction.LEFT, Direction.RIGHT };
		for (int d : directions) {
			a.setDirection(d);
			a.move(c);
			assertEquals(100, a.getX());
			assertEquals(100, a.getY());
		}
	}

	// ---------- setImage ----------

	@Test
	void setImageShowsTheUpImageWhenMovingUp() {
		TestA a = new TestA(0, 0);
		a.setDirection(Direction.UP);
		a.setImage();
		assertSame(a.image(0), a.getCurrentImage());
	}

	@Test
	void setImageShowsTheDownImageWhenMovingDown() {
		TestA a = new TestA(0, 0);
		a.setDirection(Direction.DOWN);
		a.setImage();
		assertSame(a.image(1), a.getCurrentImage());
	}

	@Test
	void setImageKeepsTheCurrentImageWhenStopped() {
		TestA a = new TestA(0, 0);
		a.setDirection(Direction.DOWN);
		a.setImage();
		a.setDirection(Direction.NONE);
		a.setImage();
		assertSame(a.image(1), a.getCurrentImage());
	}

	// ---------- keys ----------

	@Test
	void upAndDownArrowsSetTheDirection() {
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
	void releasingAnArrowKeyStopsTheObject() {
		TestA a = new TestA(0, 0);
		a.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void releasingTabDoesNotStopTheObject() {
		TestA a = new TestA(0, 0);
		a.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.DOWN, a.getDirection());
	}

	@Test
	void keyTypedDoesNothing() {
		TestA a = new TestA(0, 0);
		a.keyTyped(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.DOWN, a.getDirection());
	}

	// ---------- border behavior (default: reverse) ----------

	@Test
	void reversesWhenItNearsTheBottomBorder() {
		TestA a = new TestA(100, 701);
		a.setDirection(Direction.DOWN);
		a.bounceOffBorder(TestSupport.panel(800, 800));
		assertEquals(Direction.UP, a.getDirection());
	}
}
