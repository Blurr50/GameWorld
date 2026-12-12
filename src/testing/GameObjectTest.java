package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Direction;
import game.GameObject;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubGameObject;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link GameObject}, using a stub subclass with 50x50 icons on an
 * 800x800 component. The 50 pixel border margin means an object heading right
 * turns when x + 50 > 750, one heading left when x < 50, and so on.
 */
class GameObjectTest {

	private final JPanel panel = TestSupport.panel(800, 800);

	private void press(StubGameObject o, int keyCode) {
		o.keyPressed(TestSupport.pressed(keyCode));
	}

	private void release(StubGameObject o, int keyCode) {
		o.keyReleased(TestSupport.released(keyCode));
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
	void startsInItsDefaultDirection() {
		StubGameObject o = new StubGameObject(0, 0, Direction.DOWN);
		assertEquals(Direction.DOWN, o.getDefaultDirection());
		assertEquals(Direction.DOWN, o.getDirection());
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
	void allowedDirectionsAreExactlyTheOnesGiven() {
		StubGameObject o = new StubGameObject(0, 0, Direction.UP, new Direction[] { Direction.UP, Direction.DOWN });
		assertTrue(o.isAllowed(Direction.UP));
		assertTrue(o.isAllowed(Direction.DOWN));
		assertFalse(o.isAllowed(Direction.LEFT));
		assertFalse(o.isAllowed(Direction.RIGHT));
		assertFalse(o.isAllowed(Direction.NONE));
	}

	// ---------- images ----------

	@Test
	void firstImageAddedIsShownInitially() {
		StubGameObject o = new StubGameObject(0, 0);
		assertSame(o.icons.get(Direction.UP), o.getCurrentImage());
	}

	@Test
	void getImageReturnsTheImageForADirectionOrNull() {
		StubGameObject o = new StubGameObject(0, 0);
		assertSame(o.icons.get(Direction.LEFT), o.getImage(Direction.LEFT));
		assertNull(o.getImage(Direction.NONE));
	}

	@Test
	void setImageShowsTheImageForTheCurrentDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		for (Direction d : TestSupport.ALL_DIRECTIONS) {
			o.setDirection(d);
			o.setImage();
			assertSame(o.icons.get(d), o.getCurrentImage());
		}
	}

	@Test
	void setImageKeepsThePreviousImageWhenStopped() {
		StubGameObject o = new StubGameObject(0, 0);
		o.setDirection(Direction.LEFT);
		o.setImage();
		o.setDirection(Direction.NONE);
		o.setImage();
		assertSame(o.icons.get(Direction.LEFT), o.getCurrentImage());
	}

	@Test
	void replacingTheDisplayedImageUpdatesTheDisplay() {
		StubGameObject o = new StubGameObject(0, 0);
		StubIcon replacement = new StubIcon(10, 10);
		o.replaceImage(Direction.UP, replacement); // UP is the image on display
		assertSame(replacement, o.getCurrentImage());
	}

	@Test
	void replacingAnImageThatIsNotDisplayedLeavesTheDisplayAlone() {
		StubGameObject o = new StubGameObject(0, 0);
		o.replaceImage(Direction.DOWN, new StubIcon(10, 10));
		assertSame(o.icons.get(Direction.UP), o.getCurrentImage());
	}

	@Test
	void drawPaintsTheCurrentImageAtTheObjectsLocation() {
		StubGameObject o = new StubGameObject(120, 340);
		StubIcon icon = (StubIcon) o.getCurrentImage();
		o.draw(panel, null);
		assertEquals(1, icon.paintCount);
		assertEquals(120, icon.lastX);
		assertEquals(340, icon.lastY);
	}

	// ---------- move ----------

	@Test
	void movesByTheVelocityInEachDirection() {
		StubGameObject o = new StubGameObject(300, 300);
		o.setVelocity(10);

		o.setDirection(Direction.UP);
		o.move(panel);
		assertEquals(290, o.getY());
		assertEquals(300, o.getX());

		o.setDirection(Direction.DOWN);
		o.move(panel);
		assertEquals(300, o.getY());

		o.setDirection(Direction.LEFT);
		o.move(panel);
		assertEquals(290, o.getX());

		o.setDirection(Direction.RIGHT);
		o.move(panel);
		assertEquals(300, o.getX());
	}

	@Test
	void stoppedObjectDoesNotMove() {
		StubGameObject o = new StubGameObject(300, 300);
		o.setVelocity(10);
		o.move(panel);
		assertEquals(300, o.getX());
		assertEquals(300, o.getY());
	}

	@Test
	void zeroVelocityDoesNotMove() {
		StubGameObject o = new StubGameObject(300, 300, Direction.RIGHT);
		o.move(panel);
		assertEquals(300, o.getX());
	}

	@Test
	void isStoppedAtEveryEdgeOfTheComponent() {
		StubGameObject up = new StubGameObject(100, 5, Direction.UP);
		up.setVelocity(10);
		up.move(panel);
		assertEquals(0, up.getY());

		StubGameObject down = new StubGameObject(100, 745, Direction.DOWN);
		down.setVelocity(10);
		down.move(panel);
		assertEquals(750, down.getY());

		StubGameObject left = new StubGameObject(5, 100, Direction.LEFT);
		left.setVelocity(10);
		left.move(panel);
		assertEquals(0, left.getX());

		StubGameObject right = new StubGameObject(745, 100, Direction.RIGHT);
		right.setVelocity(10);
		right.move(panel);
		assertEquals(750, right.getX());
	}

	@Test
	void onlyTheAxisBeingMovedIsClamped() {
		StubGameObject o = new StubGameObject(-20, 300, Direction.DOWN);
		o.setVelocity(10);
		o.move(panel);
		assertEquals(-20, o.getX());
		assertEquals(310, o.getY());
	}

	// ---------- default direction, stop ----------

	@Test
	void resetReturnsToTheDefaultDirection() {
		StubGameObject o = new StubGameObject(0, 0, Direction.UP);
		o.setDirection(Direction.DOWN);
		o.resetToDefaultDirection();
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void stopSetsDirectionToNone() {
		StubGameObject o = new StubGameObject(0, 0, Direction.UP);
		o.stop();
		assertEquals(Direction.NONE, o.getDirection());
		assertEquals(Direction.UP, o.getDefaultDirection());
	}

	@Test
	void resetForgetsHeldKeys() {
		StubGameObject o = new StubGameObject(0, 0, Direction.DOWN);
		press(o, KeyEvent.VK_UP);
		o.resetToDefaultDirection();
		release(o, KeyEvent.VK_UP); // key was held before the reset
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void stopForgetsHeldKeys() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		o.stop();
		press(o, KeyEvent.VK_LEFT);
		release(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.NONE, o.getDirection()); // not back to UP
	}

	// ---------- keyboard ----------

	@Test
	void arrowKeysSetTheDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		assertEquals(Direction.UP, o.getDirection());
		press(o, KeyEvent.VK_DOWN);
		assertEquals(Direction.DOWN, o.getDirection());
		press(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.LEFT, o.getDirection());
		press(o, KeyEvent.VK_RIGHT);
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	@Test
	void arrowKeysTheObjectDoesNotAllowAreIgnored() {
		StubGameObject o = new StubGameObject(0, 0, Direction.DOWN, new Direction[] { Direction.UP, Direction.DOWN });
		press(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.DOWN, o.getDirection());
		press(o, KeyEvent.VK_RIGHT);
		assertEquals(Direction.DOWN, o.getDirection());
		release(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void nonArrowKeysAreIgnored() {
		StubGameObject o = new StubGameObject(0, 0, Direction.UP);
		int[] keys = { KeyEvent.VK_A, KeyEvent.VK_TAB, KeyEvent.VK_SHIFT, KeyEvent.VK_SPACE };
		for (int key : keys) {
			press(o, key);
			release(o, key);
			assertEquals(Direction.UP, o.getDirection());
		}
	}

	@Test
	void releasingTheOnlyHeldArrowStopsTheObject() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		release(o, KeyEvent.VK_UP);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void releasingTheNewestOfTwoHeldArrowsGoesBackToTheOlderOne() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		press(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.LEFT, o.getDirection());
		release(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.UP, o.getDirection());
		release(o, KeyEvent.VK_UP);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void releasingTheOlderOfTwoHeldArrowsKeepsTheNewerDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		press(o, KeyEvent.VK_LEFT);
		release(o, KeyEvent.VK_UP);
		assertEquals(Direction.LEFT, o.getDirection());
		release(o, KeyEvent.VK_LEFT);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void keyAutoRepeatNeedsOnlyOneRelease() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_RIGHT);
		press(o, KeyEvent.VK_RIGHT);
		press(o, KeyEvent.VK_RIGHT);
		release(o, KeyEvent.VK_RIGHT);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void pressingAnArrowAgainMakesItTheNewestHeldKey() {
		StubGameObject o = new StubGameObject(0, 0);
		press(o, KeyEvent.VK_UP);
		press(o, KeyEvent.VK_LEFT);
		press(o, KeyEvent.VK_UP); // repeat of the older key
		release(o, KeyEvent.VK_UP);
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void releasingAnArrowThatWasNeverPressedIsIgnored() {
		StubGameObject o = new StubGameObject(0, 0, Direction.DOWN);
		release(o, KeyEvent.VK_UP);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void keyTypedDoesNothing() {
		StubGameObject o = new StubGameObject(0, 0, Direction.DOWN);
		o.keyTyped(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.DOWN, o.getDirection());
	}

	// ---------- bounceOffBorder ----------

	@Test
	void movingUpTurnsDownWithin50PixelsOfTheTop() {
		StubGameObject o = new StubGameObject(300, 49, Direction.UP);
		o.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void movingUpKeepsGoingAtExactly50PixelsFromTheTop() {
		StubGameObject o = new StubGameObject(300, 50, Direction.UP);
		o.bounceOffBorder(panel);
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void movingDownTurnsUpWithin50PixelsOfTheBottom() {
		StubGameObject o = new StubGameObject(300, 701, Direction.DOWN);
		o.bounceOffBorder(panel);
		assertEquals(Direction.UP, o.getDirection());
	}

	@Test
	void movingDownKeepsGoingAtExactly50PixelsFromTheBottom() {
		StubGameObject o = new StubGameObject(300, 700, Direction.DOWN);
		o.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, o.getDirection());
	}

	@Test
	void movingLeftTurnsRightWithin50PixelsOfTheLeftEdge() {
		StubGameObject o = new StubGameObject(49, 300, Direction.LEFT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	@Test
	void movingLeftKeepsGoingAtExactly50PixelsFromTheLeftEdge() {
		StubGameObject o = new StubGameObject(50, 300, Direction.LEFT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void movingRightTurnsLeftWithin50PixelsOfTheRightEdge() {
		StubGameObject o = new StubGameObject(701, 300, Direction.RIGHT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.LEFT, o.getDirection());
	}

	@Test
	void movingRightKeepsGoingAtExactly50PixelsFromTheRightEdge() {
		StubGameObject o = new StubGameObject(700, 300, Direction.RIGHT);
		o.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, o.getDirection());
	}

	@Test
	void objectInTheMiddleIsNeverTurned() {
		for (Direction d : TestSupport.ALL_DIRECTIONS) {
			StubGameObject o = new StubGameObject(400, 400, d);
			o.bounceOffBorder(panel);
			assertEquals(d, o.getDirection());
		}
	}

	@Test
	void movingAwayFromANearbyEdgeIsNotTurned() {
		StubGameObject down = new StubGameObject(300, 0, Direction.DOWN); // near the top, heading down
		down.bounceOffBorder(panel);
		assertEquals(Direction.DOWN, down.getDirection());

		StubGameObject right = new StubGameObject(0, 300, Direction.RIGHT); // near the left, heading right
		right.bounceOffBorder(panel);
		assertEquals(Direction.RIGHT, right.getDirection());
	}

	@Test
	void stoppedObjectNearAnEdgeStaysStopped() {
		StubGameObject o = new StubGameObject(0, 0, Direction.NONE);
		o.bounceOffBorder(panel);
		assertEquals(Direction.NONE, o.getDirection());
	}

	@Test
	void bounceUsesTheSizeOfTheComponentGiven() {
		JPanel small = TestSupport.panel(300, 300);
		StubGameObject o = new StubGameObject(210, 100, Direction.RIGHT); // 210 + 50 > 300 - 50
		o.bounceOffBorder(small);
		assertEquals(Direction.LEFT, o.getDirection());

		StubGameObject same = new StubGameObject(210, 100, Direction.RIGHT);
		same.bounceOffBorder(panel); // far from the edge of the big panel
		assertEquals(Direction.RIGHT, same.getDirection());
	}

	// ---------- getBounceDirection (default behavior is a 180 degree turn)
	// ----------

	@Test
	void defaultBounceReversesTheDirection() {
		StubGameObject o = new StubGameObject(0, 0);
		for (Direction d : Direction.values()) {
			assertEquals(d.opposite(), o.bounceDirection(d));
		}
	}

	@Test
	void borderMarginIsFiftyPixels() {
		assertEquals(50, GameObject.BORDER_MARGIN);
	}
}
