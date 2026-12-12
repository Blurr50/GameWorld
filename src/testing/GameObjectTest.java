package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import game.Direction;
import game.GameObject;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubGameObject;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link GameObject}, using a stub subclass with a 50x50 icon on an
 * 800x800 component. The 50 pixel border margin means a right-moving object
 * turns when x + 50 > 750, a left-moving one when x < 50, and so on.
 */
class GameObjectTest {

	private final JPanel panel = TestSupport.panel(800, 800);

	private StubGameObject objectAt(int x, int y, int direction) {
		return new StubGameObject(x, y, direction);
	}

	// ---------- construction, getters and setters ----------

	@Test
	void newObjectIsStationaryAtItsStartLocation() {
		StubGameObject o = new StubGameObject(12, 34);
		assertEquals(12, o.getX());
		assertEquals(34, o.getY());
		assertEquals(0, o.getVelocity());
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void settersUpdateTheMatchingGetters() {
		StubGameObject o = new StubGameObject(0, 0);
		o.setX(7);
		o.setY(8);
		o.setVelocity(9);
		o.setDirection(Direction.DOWN);
		assertEquals(7, o.getX());
		assertEquals(8, o.getY());
		assertEquals(9, o.getVelocity());
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void currentImageIsTheFirstImageInitially() {
		StubGameObject o = new StubGameObject(0, 0);
		assertEquals(TestSupport.ICON_SIZE, o.getCurrentImage().getIconWidth());
	}

	// ---------- draw ----------

	@Test
	void drawPaintsTheCurrentImageAtTheObjectsLocation() {
		StubGameObject o = new StubGameObject(120, 340);
		StubIcon icon = (StubIcon) o.getCurrentImage();
		o.draw(panel, null);
		assertEquals(1, icon.paintCount.get());
		assertEquals(120, icon.lastX);
		assertEquals(340, icon.lastY);
	}

	// ---------- default direction ----------

	@Test
	void resetReturnsToTheRememberedDefaultDirection() {
		StubGameObject o = objectAt(0, 0, Direction.UP);
		o.rememberDefaultDirection();
		o.setDirection(Direction.DOWN);
		o.resetToDefaultDirection();
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void resetWithoutRememberingGoesToNone() {
		StubGameObject o = objectAt(0, 0, Direction.UP);
		o.resetToDefaultDirection();
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void rememberingTwiceKeepsTheLatestDefault() {
		StubGameObject o = objectAt(0, 0, Direction.UP);
		o.rememberDefaultDirection();
		o.setDirection(Direction.RIGHT);
		o.rememberDefaultDirection();
		o.setDirection(Direction.NONE);
		o.resetToDefaultDirection();
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	// ---------- bounceOffBorder: top edge ----------

	@Test
	void movingUpTurnsDownWhenWithin50PixelsOfTheTop() {
		StubGameObject o = objectAt(300, 49, Direction.UP);
		o.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void movingUpKeepsGoingWhenExactly50PixelsFromTheTop() {
		StubGameObject o = objectAt(300, 50, Direction.UP);
		o.bounceOffBorder(panel);
		assertEquals(Direction.UP, o.getDirection());
	}

	// ---------- bounceOffBorder: bottom edge ----------

	@Test
	void movingDownTurnsUpWhenWithin50PixelsOfTheBottom() {
		StubGameObject o = objectAt(300, 701, Direction.DOWN);
		o.bounceOffBorder(panel);
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void movingDownKeepsGoingWhenExactly50PixelsFromTheBottom() {
		StubGameObject o = objectAt(300, 700, Direction.DOWN);
		o.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	// ---------- bounceOffBorder: right edge (Direction.LEFT moves toward +x)
	// ----------

	@Test
	void movingTowardTheRightEdgeTurnsAroundWithin50Pixels() {
		StubGameObject o = objectAt(701, 300, Direction.LEFT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	@Test
	void movingTowardTheRightEdgeKeepsGoingAtExactly50Pixels() {
		StubGameObject o = objectAt(700, 300, Direction.LEFT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, o.getDirection());
	}

	// ---------- bounceOffBorder: left edge (Direction.RIGHT moves toward -x)
	// ----------

	@Test
	void movingTowardTheLeftEdgeTurnsAroundWithin50Pixels() {
		StubGameObject o = objectAt(49, 300, Direction.RIGHT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void movingTowardTheLeftEdgeKeepsGoingAtExactly50Pixels() {
		StubGameObject o = objectAt(50, 300, Direction.RIGHT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	// ---------- bounceOffBorder: other cases ----------

	@Test
	void objectInTheMiddleIsNeverTurned() {
		int[] directions = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };
		for (int d : directions) {
			StubGameObject o = objectAt(400, 400, d);
			o.bounceOffBorder(panel);
			assertEquals(d, o.getDirection());
		}
	}

	@Test
	void movingAwayFromANearbyEdgeIsNotTurned() {
		// Near the top but heading down: must not flip back (avoids jitter).
		StubGameObject down = objectAt(300, 0, Direction.DOWN);
		down.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, down.getDirection());

		// Near the left edge but heading toward +x.
		StubGameObject right = objectAt(0, 300, Direction.LEFT);
		right.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, right.getDirection());
	}

	@Test
	void stoppedObjectNearAnEdgeStaysStopped() {
		StubGameObject o = objectAt(0, 0, Direction.NONE);
		o.bounceOffBorder(panel);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void bounceUsesTheSizeOfTheComponentGiven() {
		JPanel small = TestSupport.panel(300, 300);
		StubGameObject o = objectAt(210, 100, Direction.LEFT); // 210 + 50 > 300 - 50
		o.bounceOffBorder(small);
		assertEquals(Direction.RIGHT, o.getDirection());

		StubGameObject same = objectAt(210, 100, Direction.LEFT);
		same.bounceOffBorder(panel); // far from the edge of the big panel
		assertEquals(Direction.LEFT, same.getDirection());
	}

	// ---------- getBounceDirection (default behavior is a 180 degree turn)
	// ----------

	@Test
	void defaultBounceReversesEachDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		assertEquals(Direction.DOWN, o.bounceDirection(Direction.UP));
		assertEquals(Direction.UP, o.bounceDirection(Direction.DOWN));
		assertEquals(Direction.RIGHT, o.bounceDirection(Direction.LEFT));
		assertEquals(Direction.LEFT, o.bounceDirection(Direction.RIGHT));
	}

	@Test
	void defaultBounceLeavesNoneUnchanged() {
		assertEquals(Direction.NONE, new StubGameObject(0, 0).bounceDirection(Direction.NONE));
	}

	@Test
	void reversingTwiceGivesTheOriginalDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		int[] directions = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };
		for (int d : directions) {
			assertEquals(d, o.bounceDirection(o.bounceDirection(d)));
		}
	}

	@Test
	void borderMarginIsFiftyPixels() {
		assertEquals(50, GameObject.BORDER_MARGIN);
	}
}
