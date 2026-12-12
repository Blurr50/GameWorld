package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import game.Canvas;
import game.GameWindow;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import testing.TestSupport.RecordingGameObject;

/**
 * Tests for {@link GameWindow}. These open a real window, so they are skipped
 * on machines without a display.
 */
class GameWindowTest {

	private GameWindow window;

	@AfterEach
	void tearDown() throws Exception {
		if (window != null) {
			SwingUtilities.invokeAndWait(() -> window.close());
		}
	}

	@Test
	void startShowsAnEightHundredPixelWindowHoldingTheCanvas() throws Exception {
		TestSupport.assumeDisplay();
		Canvas canvas = new Canvas();

		SwingUtilities.invokeAndWait(() -> {
			window = new GameWindow(canvas);
			window.start();
		});

		assertTrue(window.getFrame().isVisible());
		assertEquals(800, window.getFrame().getWidth());
		assertEquals(800, window.getFrame().getHeight());
		assertSame(window.getFrame(), SwingUtilities.getWindowAncestor(canvas));
	}

	@Test
	void startRunsTheGameLoop() throws Exception {
		TestSupport.assumeDisplay();
		Canvas canvas = new Canvas();
		RecordingGameObject object = new RecordingGameObject(300, 300);
		canvas.addGameObject(object);

		SwingUtilities.invokeAndWait(() -> {
			window = new GameWindow(canvas);
			window.start();
		});

		long deadline = System.currentTimeMillis() + 3000;
		while (object.moveCalls < 2 && System.currentTimeMillis() < deadline) {
			Thread.sleep(25);
		}
		assertTrue(object.moveCalls >= 2, "the timer should be ticking the canvas");
	}

	@Test
	void closeStopsTheGameLoopAndHidesTheWindow() throws Exception {
		TestSupport.assumeDisplay();
		Canvas canvas = new Canvas();
		RecordingGameObject object = new RecordingGameObject(300, 300);
		canvas.addGameObject(object);
		SwingUtilities.invokeAndWait(() -> {
			window = new GameWindow(canvas);
			window.start();
		});

		SwingUtilities.invokeAndWait(() -> window.close());
		int movesAtClose = object.moveCalls;
		Thread.sleep(150);

		assertEquals(movesAtClose, object.moveCalls);
		assertTrue(!window.getFrame().isDisplayable());
	}
}
