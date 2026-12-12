package testing;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Canvas;
import game.Direction;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testing.TestSupport.RecordingGameObject;
import testing.TestSupport.StubIcon;

/**
 * Tests for {@link Canvas}: TAB switching, key forwarding, returning objects to
 * their default movement, the border rules in the game loop, and the fading red
 * square. The canvas has no window or timer of its own, so these run without a
 * display and tick the game loop by hand.
 */
class CanvasTest {

	private Canvas canvas;

	@BeforeEach
	void setUp() {
		canvas = new Canvas();
		canvas.setSize(800, 800);
	}

	private void pressTab() {
		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_TAB));
		canvas.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
	}

	private void tick(int times) {
		for (int i = 0; i < times; i++) {
			canvas.actionPerformed(null);
		}
	}

	/** Paints the canvas onto an image and returns the ARGB pixel at (x, y). */
	private int pixelAfterPaint(int x, int y) {
		BufferedImage image = new BufferedImage(800, 800, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		canvas.paint(g);
		g.dispose();
		return image.getRGB(x, y);
	}

	private static int alphaOf(int argb) {
		return argb >>> 24;
	}

	// ---------- which object is controlled ----------

	@Test
	void emptyCanvasHasNoControlledObject() {
		assertNull(canvas.getControlledObject());
	}

	@Test
	void theFirstObjectAddedIsControlled() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		canvas.addGameObject(first);
		canvas.addGameObject(new RecordingGameObject(400, 400));
		assertSame(first, canvas.getControlledObject());
	}

	@Test
	void tabMovesControlToTheNextObjectAndWrapsAround() {
		RecordingGameObject a = new RecordingGameObject(100, 100);
		RecordingGameObject b = new RecordingGameObject(200, 200);
		RecordingGameObject c = new RecordingGameObject(300, 300);
		canvas.addGameObject(a);
		canvas.addGameObject(b);
		canvas.addGameObject(c);

		pressTab();
		assertSame(b, canvas.getControlledObject());
		pressTab();
		assertSame(c, canvas.getControlledObject());
		pressTab();
		assertSame(a, canvas.getControlledObject());
	}

	@Test
	void tabWithNoObjectsDoesNotThrow() {
		assertDoesNotThrow(this::pressTab);
		assertNull(canvas.getControlledObject());
	}

	@Test
	void tabWorksWithASingleObject() {
		RecordingGameObject only = new RecordingGameObject(300, 300, Direction.UP);
		canvas.addGameObject(only);
		assertDoesNotThrow(this::pressTab);
		assertSame(only, canvas.getControlledObject());
		assertEquals(Direction.NONE, only.getDirection());
	}

	// ---------- default movement ----------

	@Test
	void tabStopsTheNewlySelectedObject() {
		canvas.addGameObject(new RecordingGameObject(300, 300, Direction.UP));
		RecordingGameObject second = new RecordingGameObject(400, 400, Direction.LEFT);
		canvas.addGameObject(second);

		pressTab();

		assertEquals(Direction.NONE, second.getDirection());
	}

	@Test
	void tabReturnsThePreviousObjectToItsDefaultDirection() {
		RecordingGameObject first = new RecordingGameObject(300, 300, Direction.UP);
		canvas.addGameObject(first);
		canvas.addGameObject(new RecordingGameObject(400, 400, Direction.LEFT));

		first.setDirection(Direction.DOWN); // the player steered it somewhere else
		pressTab();

		assertEquals(Direction.UP, first.getDirection());
	}

	@Test
	void anObjectComesBackToItsDefaultEachTimeItIsLeft() {
		RecordingGameObject a = new RecordingGameObject(100, 100, Direction.UP);
		RecordingGameObject b = new RecordingGameObject(200, 200, Direction.LEFT);
		canvas.addGameObject(a);
		canvas.addGameObject(b);

		pressTab(); // a -> default UP, b selected and stopped
		pressTab(); // b -> default LEFT, a selected and stopped

		assertEquals(Direction.LEFT, b.getDirection());
		assertEquals(Direction.NONE, a.getDirection());
	}

	@Test
	void arrowHeldWhenTabbingAwayDoesNotMoveTheOldObjectAfterwards() {
		RecordingGameObject first = new RecordingGameObject(300, 300, Direction.DOWN);
		RecordingGameObject second = new RecordingGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		pressTab(); // arrow still physically held
		canvas.keyReleased(TestSupport.released(KeyEvent.VK_LEFT)); // goes to the new object

		assertEquals(Direction.DOWN, first.getDirection());
		assertEquals(Direction.NONE, second.getDirection());
	}

	// ---------- key forwarding ----------

	@Test
	void keysGoToTheControlledObjectOnly() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		RecordingGameObject second = new RecordingGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_LEFT));
		canvas.keyReleased(TestSupport.released(KeyEvent.VK_LEFT));

		assertEquals(1, first.pressed.size());
		assertEquals(KeyEvent.VK_LEFT, (int) first.pressed.get(0));
		assertEquals(1, first.released.size());
		assertEquals(0, second.pressed.size());
		assertEquals(0, second.released.size());
	}

	@Test
	void keysGoToTheObjectSelectedByTab() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		RecordingGameObject second = new RecordingGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab();
		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));

		assertEquals(0, first.pressed.size());
		assertEquals(1, second.pressed.size());
		assertEquals(Direction.DOWN, second.getDirection());
	}

	@Test
	void arrowKeysSteerTheControlledObject() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		canvas.addGameObject(first);

		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(Direction.UP, first.getDirection());
		canvas.keyReleased(TestSupport.released(KeyEvent.VK_UP));
		assertEquals(Direction.NONE, first.getDirection());
	}

	@Test
	void tabItselfIsNotForwardedToObjects() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		RecordingGameObject second = new RecordingGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab();

		assertEquals(0, first.pressed.size());
		assertEquals(0, first.released.size());
		assertEquals(0, second.pressed.size());
		assertEquals(0, second.released.size());
	}

	@Test
	void keysWithNoObjectsDoNotThrow() {
		assertDoesNotThrow(() -> canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_UP)));
		assertDoesNotThrow(() -> canvas.keyReleased(TestSupport.released(KeyEvent.VK_UP)));
		assertDoesNotThrow(() -> canvas.keyTyped(TestSupport.pressed(KeyEvent.VK_UP)));
	}

	@Test
	void canvasCanReceiveFocusAndTabKeys() {
		assertTrue(canvas.isFocusable());
		assertTrue(!canvas.getFocusTraversalKeysEnabled());
	}

	// ---------- game loop ----------

	@Test
	void everyTickMovesAndUpdatesEveryObject() {
		RecordingGameObject first = new RecordingGameObject(300, 300);
		RecordingGameObject second = new RecordingGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		tick(3);

		assertEquals(3, first.moveCalls);
		assertEquals(3, second.moveCalls);
		assertEquals(3, first.setImageCalls);
		assertEquals(3, second.setImageCalls);
	}

	@Test
	void tickWithNoObjectsDoesNotThrow() {
		assertDoesNotThrow(() -> tick(1));
	}

	@Test
	void computerObjectsTurnAroundNearABorder() {
		canvas.addGameObject(new RecordingGameObject(300, 300, Direction.UP));
		RecordingGameObject computer = new RecordingGameObject(400, 0, Direction.UP); // within 50px of the top
		canvas.addGameObject(computer);

		tick(1);

		assertEquals(Direction.DOWN, computer.getDirection());
	}

	@Test
	void theControlledObjectDoesNotTurnAroundNearABorder() {
		RecordingGameObject controlled = new RecordingGameObject(300, 0, Direction.UP);
		canvas.addGameObject(controlled);
		canvas.addGameObject(new RecordingGameObject(400, 300, Direction.UP));

		tick(3);

		assertEquals(Direction.UP, controlled.getDirection());
	}

	@Test
	void afterTabbingTheNewObjectIsTheOneExemptFromTurning() {
		RecordingGameObject first = new RecordingGameObject(300, 0, Direction.UP);
		RecordingGameObject second = new RecordingGameObject(400, 0, Direction.UP);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab(); // second is controlled (and stopped); first is back to UP
		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_UP)); // steer second toward the top
		tick(3);

		assertEquals(Direction.UP, second.getDirection());
		assertEquals(Direction.DOWN, first.getDirection()); // now a computer object, so it turns
	}

	// ---------- the red square: state ----------

	@Test
	void theRedSquareStartsFullyVisibleWhenTheFirstObjectIsAdded() {
		assertEquals(0f, canvas.getHighlightAlpha(), 0.0001f);
		canvas.addGameObject(new RecordingGameObject(300, 300));
		assertEquals(1f, canvas.getHighlightAlpha(), 0.0001f);
	}

	@Test
	void addingMoreObjectsDoesNotRestartTheFade() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(10);
		canvas.addGameObject(new RecordingGameObject(400, 400));
		assertEquals(0.6f, canvas.getHighlightAlpha(), 0.001f);
	}

	@Test
	void theRedSquareFadesByAFixedStepEachTick() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(1);
		assertEquals(0.96f, canvas.getHighlightAlpha(), 0.001f);
		tick(9);
		assertEquals(0.6f, canvas.getHighlightAlpha(), 0.001f);
	}

	@Test
	void theRedSquareFadesToZeroAndStaysThere() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(60);
		assertEquals(0f, canvas.getHighlightAlpha(), 0.0001f);
	}

	@Test
	void tabRestartsTheFade() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		canvas.addGameObject(new RecordingGameObject(400, 400));
		tick(60);
		pressTab();
		assertEquals(1f, canvas.getHighlightAlpha(), 0.0001f);
	}

	// ---------- painting ----------

	@Test
	void paintDrawsEveryObjectAtItsLocation() {
		RecordingGameObject first = new RecordingGameObject(100, 150);
		RecordingGameObject second = new RecordingGameObject(200, 250);
		canvas.addGameObject(first);
		canvas.addGameObject(second);
		StubIcon firstIcon = (StubIcon) first.getCurrentImage();
		StubIcon secondIcon = (StubIcon) second.getCurrentImage();

		pixelAfterPaint(0, 0);

		assertEquals(1, firstIcon.paintCount);
		assertEquals(100, firstIcon.lastX);
		assertEquals(150, firstIcon.lastY);
		assertEquals(1, secondIcon.paintCount);
		assertEquals(200, secondIcon.lastX);
		assertEquals(250, secondIcon.lastY);
	}

	@Test
	void paintWithNoObjectsDoesNotThrow() {
		assertDoesNotThrow(() -> pixelAfterPaint(0, 0));
	}

	// The 50x50 object at (300, 300) is highlighted by a 70x70 square whose
	// left edge is at x = 290, so pixel (290, 325) lies on the red outline.
	private static final int OUTLINE_X = 290;
	private static final int OUTLINE_Y = 325;

	@Test
	void aRedSquareIsDrawnAroundTheControlledObjectAtStartup() {
		canvas.addGameObject(new RecordingGameObject(300, 300));

		int argb = pixelAfterPaint(OUTLINE_X, OUTLINE_Y);

		assertEquals(255, alphaOf(argb), 1);
		assertEquals(255, (argb >> 16) & 0xFF, "red");
		assertEquals(0, (argb >> 8) & 0xFF, "green");
		assertEquals(0, argb & 0xFF, "blue");
	}

	@Test
	void theDrawnSquareIsAsTransparentAsTheCurrentFadeLevel() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(10); // alpha 0.6 -> about 153 of 255

		assertEquals(153, alphaOf(pixelAfterPaint(OUTLINE_X, OUTLINE_Y)), 3);
	}

	@Test
	void noSquareIsDrawnOnceItHasFaded() {
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(30);

		assertEquals(0, alphaOf(pixelAfterPaint(OUTLINE_X, OUTLINE_Y)));
	}

	@Test
	void tabDrawsTheSquareAroundTheNewObject() {
		canvas.addGameObject(new RecordingGameObject(100, 100));
		canvas.addGameObject(new RecordingGameObject(300, 300));
		tick(30);
		assertEquals(0, alphaOf(pixelAfterPaint(OUTLINE_X, OUTLINE_Y)));

		pressTab();

		assertEquals(255, alphaOf(pixelAfterPaint(OUTLINE_X, OUTLINE_Y)), 1);
		assertEquals(0, alphaOf(pixelAfterPaint(90, 125)), "not around the old object");
	}

	@Test
	void theSquareFollowsTheControlledObject() {
		RecordingGameObject obj = new RecordingGameObject(300, 300);
		canvas.addGameObject(obj);

		obj.setX(500); // the square's left edge should now be at 490

		assertEquals(255, alphaOf(pixelAfterPaint(490, 325)), 1);
		assertEquals(0, alphaOf(pixelAfterPaint(OUTLINE_X, OUTLINE_Y)));
	}
}
