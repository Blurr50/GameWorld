package testing;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Canvas;
import game.Direction;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testing.TestSupport.StubGameObject;
import testing.TestSupport.StubIcon;
import testing.TestSupport.StubKeyGameObject;

/**
 * Tests for {@link Canvas}: TAB switching, key forwarding, returning objects to
 * their default movement, the border rules in the game loop, and the fading red
 * square. {@code Canvas} opens a real window, so these tests are skipped on
 * machines without a display.
 * <p>
 * The canvas's own timer keeps running during a test, so the assertions are
 * written to hold no matter how many extra ticks happen.
 */
class CanvasTest {

	private Canvas canvas;

	@BeforeEach
	void setUp() {
		TestSupport.assumeDisplay();
		canvas = new Canvas();
	}

	@AfterEach
	void tearDown() {
		TestSupport.closeCanvas(canvas);
	}

	private void pressTab() {
		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_TAB));
		canvas.keyReleased(TestSupport.released(KeyEvent.VK_TAB));
	}

	/** Paints the canvas onto an image and returns the ARGB pixel at (x, y). */
	private int pixelAfterPaint(int x, int y) {
		BufferedImage image = new BufferedImage(800, 800, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		canvas.paint(g);
		g.dispose();
		return image.getRGB(x, y);
	}

	private void tick(int times) {
		for (int i = 0; i < times; i++) {
			canvas.actionPerformed(null);
		}
	}

	// ---------- TAB switching ----------

	@Test
	void tabWithNoObjectsDoesNotThrow() {
		assertDoesNotThrow(this::pressTab);
	}

	@Test
	void tabStopsTheNewlySelectedObject() {
		StubKeyGameObject first = new StubKeyGameObject(300, 300, Direction.UP);
		StubKeyGameObject second = new StubKeyGameObject(400, 400, Direction.LEFT);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab();

		assertEquals(Direction.NONE, second.getDirection());
	}

	@Test
	void tabReturnsThePreviousObjectToItsDefaultDirection() {
		StubKeyGameObject first = new StubKeyGameObject(300, 300, Direction.UP);
		StubKeyGameObject second = new StubKeyGameObject(400, 400, Direction.LEFT);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		first.setDirection(Direction.DOWN); // player steered it somewhere else
		pressTab();

		assertEquals(Direction.UP, first.getDirection());
	}

	@Test
	void tabWrapsAroundToTheFirstObject() {
		StubKeyGameObject first = new StubKeyGameObject(300, 300, Direction.UP);
		StubKeyGameObject second = new StubKeyGameObject(400, 400, Direction.LEFT);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab();
		pressTab();

		assertEquals(Direction.NONE, first.getDirection());
		assertEquals(Direction.LEFT, second.getDirection());

		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_UP));
		assertEquals(1, first.pressed.size());
		assertEquals(0, second.pressed.size());
	}

	@Test
	void tabWorksWithASingleObject() {
		StubKeyGameObject only = new StubKeyGameObject(300, 300, Direction.UP);
		canvas.addGameObject(only);
		assertDoesNotThrow(this::pressTab);
		assertEquals(Direction.NONE, only.getDirection());
	}

	// ---------- key forwarding ----------

	@Test
	void keysGoToTheFirstObjectInitially() {
		StubKeyGameObject first = new StubKeyGameObject(300, 300);
		StubKeyGameObject second = new StubKeyGameObject(400, 400);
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
		StubKeyGameObject first = new StubKeyGameObject(300, 300);
		StubKeyGameObject second = new StubKeyGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab();
		canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_DOWN));

		assertEquals(0, first.pressed.size());
		assertEquals(1, second.pressed.size());
	}

	@Test
	void tabItselfIsNotForwardedToObjects() {
		StubKeyGameObject first = new StubKeyGameObject(300, 300);
		StubKeyGameObject second = new StubKeyGameObject(400, 400);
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
	void keysForAnObjectThatIsNotAKeyListenerAreIgnored() {
		StubGameObject plain = new StubGameObject(300, 300, Direction.UP);
		canvas.addGameObject(plain);
		assertDoesNotThrow(() -> canvas.keyPressed(TestSupport.pressed(KeyEvent.VK_UP)));
		assertDoesNotThrow(() -> canvas.keyReleased(TestSupport.released(KeyEvent.VK_UP)));
	}

	// ---------- game loop ----------

	@Test
	void everyTickMovesAndUpdatesEveryObject() {
		StubGameObject first = new StubGameObject(300, 300);
		StubGameObject second = new StubGameObject(400, 400);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		int firstMoves = first.moveCalls.get();
		int secondMoves = second.moveCalls.get();
		int firstImages = first.setImageCalls.get();
		int secondImages = second.setImageCalls.get();

		tick(1);

		assertTrue(first.moveCalls.get() > firstMoves);
		assertTrue(second.moveCalls.get() > secondMoves);
		assertTrue(first.setImageCalls.get() > firstImages);
		assertTrue(second.setImageCalls.get() > secondImages);
	}

	@Test
	void tickWithNoObjectsDoesNotThrow() {
		assertDoesNotThrow(() -> tick(1));
	}

	@Test
	void computerObjectsTurnAroundNearABorder() {
		StubGameObject controlled = new StubGameObject(300, 300, Direction.UP);
		StubGameObject computer = new StubGameObject(400, 0, Direction.UP); // within 50px of the top
		canvas.addGameObject(controlled);
		canvas.addGameObject(computer);

		tick(1);

		assertEquals(Direction.DOWN, computer.getDirection());
	}

	@Test
	void theControlledObjectDoesNotTurnAroundNearABorder() {
		StubGameObject controlled = new StubGameObject(300, 0, Direction.UP); // within 50px of the top
		StubGameObject computer = new StubGameObject(400, 300, Direction.UP);
		canvas.addGameObject(controlled);
		canvas.addGameObject(computer);

		tick(3);

		assertEquals(Direction.UP, controlled.getDirection());
	}

	@Test
	void afterTabbingTheNewObjectIsTheOneExemptFromTurning() {
		StubGameObject first = new StubGameObject(300, 0, Direction.UP);
		StubGameObject second = new StubGameObject(400, 0, Direction.UP);
		canvas.addGameObject(first);
		canvas.addGameObject(second);

		pressTab(); // second is controlled (and stopped), first returns to default UP
		second.setDirection(Direction.UP); // the player steers it toward the top
		tick(3);

		assertEquals(Direction.UP, second.getDirection());
		assertEquals(Direction.DOWN, first.getDirection()); // now a computer object, so it turns
	}

	// ---------- painting ----------

	@Test
	void paintDrawsEveryObject() {
		StubGameObject first = new StubGameObject(100, 150);
		StubGameObject second = new StubGameObject(200, 250);
		canvas.addGameObject(first);
		canvas.addGameObject(second);
		StubIcon firstIcon = (StubIcon) first.getCurrentImage();
		StubIcon secondIcon = (StubIcon) second.getCurrentImage();

		pixelAfterPaint(0, 0);

		assertTrue(firstIcon.paintCount.get() >= 1);
		assertTrue(secondIcon.paintCount.get() >= 1);
		assertEquals(100, firstIcon.lastX);
		assertEquals(150, firstIcon.lastY);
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
	void aRedSquareIsShownAroundTheFirstObjectAtStartup() {
		canvas.addGameObject(new StubGameObject(300, 300));

		int argb = pixelAfterPaint(OUTLINE_X, OUTLINE_Y);

		assertTrue((argb >>> 24) > 0, "outline should be visible");
		assertTrue(((argb >> 16) & 0xFF) > 240, "outline should be red");
		assertTrue(((argb >> 8) & 0xFF) < 15, "outline should have no green");
		assertTrue((argb & 0xFF) < 15, "outline should have no blue");
	}

	@Test
	void theRedSquareFadesAwayOverTime() {
		canvas.addGameObject(new StubGameObject(300, 300));

		tick(30); // 30 steps of 0.04 is more than the full 1.0 opacity

		assertEquals(0, pixelAfterPaint(OUTLINE_X, OUTLINE_Y) >>> 24);
	}

	@Test
	void theRedSquareFadesGraduallyRatherThanVanishingAtOnce() {
		canvas.addGameObject(new StubGameObject(300, 300));

		int before = pixelAfterPaint(OUTLINE_X, OUTLINE_Y) >>> 24;
		tick(10);
		int after = pixelAfterPaint(OUTLINE_X, OUTLINE_Y) >>> 24;

		assertTrue(after > 0, "still partly visible after 10 ticks");
		assertTrue(after < before, "less opaque than before");
	}

	@Test
	void tabShowsTheRedSquareAgainAroundTheNewObject() {
		canvas.addGameObject(new StubGameObject(100, 100));
		canvas.addGameObject(new StubGameObject(300, 300));
		tick(30); // let the startup square fade
		assertEquals(0, pixelAfterPaint(OUTLINE_X, OUTLINE_Y) >>> 24);

		pressTab(); // second object is now controlled

		int argb = pixelAfterPaint(OUTLINE_X, OUTLINE_Y);
		assertTrue((argb >>> 24) > 0, "square should reappear around the new object");
		assertTrue(((argb >> 16) & 0xFF) > 240);
	}

	@Test
	void theRedSquareFollowsTheControlledObject() {
		StubGameObject obj = new StubGameObject(300, 300);
		canvas.addGameObject(obj);

		obj.setX(500); // square's left edge should now be at 490
		int atNewSpot = pixelAfterPaint(490, 325);
		int atOldSpot = pixelAfterPaint(OUTLINE_X, OUTLINE_Y);

		assertTrue((atNewSpot >>> 24) > 0);
		assertEquals(0, atOldSpot >>> 24);
	}
}
