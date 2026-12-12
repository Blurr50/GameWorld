package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import game.Canvas;
import game.Direction;
import game.Type_D_GameObject;
import java.awt.event.KeyEvent;
import javax.swing.Icon;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Type_D_GameObject}: moves in all four directions and starts
 * stationary. Tests that call {@code move} need a real {@link Canvas}, so they
 * are skipped on machines without a display.
 */
class TypeDGameObjectTest {

	/** Type D with its image files replaced by 50x50 stub icons. */
	private static class TestD extends Type_D_GameObject {
		TestD(int x, int y) {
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
	void startsStationaryWithFourImages() {
		TestD d = new TestD(200, 200);
		assertEquals(Direction.NONE, d.getDirection());
		assertEquals(4, d.imageCount());
		assertEquals(200, d.getX());
		assertEquals(200, d.getY());
	}

	// ---------- move ----------

	@Test
	void movesInEachDirection() {
		Canvas canvas = canvas();
		TestD d = new TestD(300, 300);
		d.setVelocity(10);

		d.setDirection(Direction.UP);
		d.move(canvas);
		assertEquals(290, d.getY());

		d.setDirection(Direction.DOWN);
		d.move(canvas);
		assertEquals(300, d.getY());

		d.setDirection(Direction.LEFT); // toward +x
		d.move(canvas);
		assertEquals(310, d.getX());

		d.setDirection(Direction.RIGHT); // toward -x
		d.move(canvas);
		assertEquals(300, d.getX());
	}

	@Test
	void stoppedObjectDoesNotMove() {
		Canvas canvas = canvas();
		TestD d = new TestD(300, 300);
		d.setVelocity(10);
		d.move(canvas);
		assertEquals(300, d.getX());
		assertEquals(300, d.getY());
	}

	@Test
	void isClampedToEveryEdgeOfTheCanvas() {
		Canvas canvas = canvas();
		int width = canvas.getWidth();
		int height = canvas.getHeight();

		TestD top = new TestD(100, 5);
		top.setVelocity(10);
		top.setDirection(Direction.UP);
		top.move(canvas);
		assertEquals(0, top.getY());

		TestD bottom = new TestD(100, height - 55);
		bottom.setVelocity(20);
		bottom.setDirection(Direction.DOWN);
		bottom.move(canvas);
		assertEquals(height - TestSupport.ICON_SIZE, bottom.getY());

		TestD right = new TestD(width - 55, 100);
		right.setVelocity(20);
		right.setDirection(Direction.LEFT);
		right.move(canvas);
		assertEquals(width - TestSupport.ICON_SIZE, right.getX());

		TestD left = new TestD(5, 100);
		left.setVelocity(10);
		left.setDirection(Direction.RIGHT);
		left.move(canvas);
		assertEquals(0, left.getX());
	}

	// ---------- setImage ----------

	@Test
	void setImageMatchesTheDirection() {
		TestD d = new TestD(0, 0);
		int[] directions = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };
		for (int i = 0; i < directions.length; i++) {
			d.setDirection(directions[i]);
			d.setImage();
			assertSame(d.image(i), d.getCurrentImage());
		}
	}

	@Test
	void setImageKeepsTheCurrentImageWhenStopped() {
		TestD d = new TestD(0, 0);
		d.setDirection(Direction.LEFT);
		d.setImage();
		d.setDirection(Direction.NONE);
		d.setImage();
		assertSame(d.image(2), d.getCurrentImage());
	}

	// ---------- keys ----------

	@Test
	void arrowKeysSetTheDirection() {
		TestD d = new TestD(0, 0);
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));
		assertEquals(Direction.DOWN, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_RIGHT));
		assertEquals(Direction.LEFT, d.getDirection());
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		assertEquals(Direction.RIGHT, d.getDirection());
	}

	@Test
	void otherKeysDoNotChangeTheDirection() {
		TestD d = new TestD(0, 0);
		d.keyPressed(TestSupport.pressed(KeyEvent.VK_A));
		assertEquals(Direction.NONE, d.getDirection());
	}

	@Test
	void releasingAnArrowKeyStopsButReleasingTabDoesNot() {
		TestD d = new TestD(0, 0);
		d.setDirection(Direction.UP);
		d.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
		assertEquals(Direction.UP, d.getDirection());
		d.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, d.getDirection());
	}

	@Test
	void keyTypedDoesNothing() {
		TestD d = new TestD(0, 0);
		d.keyTyped(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, d.getDirection());
	}

	// ---------- border behavior (default: reverse) ----------

	@Test
	void reversesWhenItNearsAnyBorder() {
		javax.swing.JPanel panel = TestSupport.panel(800, 800);

		TestD up = new TestD(300, 49);
		up.setDirection(Direction.UP);
		up.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, up.getDirection());

		TestD down = new TestD(300, 701);
		down.setDirection(Direction.DOWN);
		down.bounceOffBorder(panel);
		assertEquals(Direction.UP, down.getDirection());

		TestD right = new TestD(701, 300);
		right.setDirection(Direction.LEFT);
		right.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, right.getDirection());

		TestD left = new TestD(49, 300);
		left.setDirection(Direction.RIGHT);
		left.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, left.getDirection());
	}
}
