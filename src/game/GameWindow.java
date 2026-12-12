package game;

import javax.swing.JFrame;
import javax.swing.Timer;

/**
 * The application window and game loop timer for a {@link Canvas}.
 * <p>
 * Keeping this separate from {@code Canvas} means the canvas can be created and
 * tested without opening a window. Create and start it on the Swing event
 * thread (see {@link MyMain}).
 */
public class GameWindow {

	/** Window width in pixels. */
	private static final int WIDTH = 800;

	/** Window height in pixels. */
	private static final int HEIGHT = 800;

	/** Milliseconds between game loop ticks. */
	private static final int TICK_MILLIS = 25;

	/** The canvas shown in the window. */
	private final Canvas canvas;

	/** The application window. */
	private final JFrame frame;

	/** Timer that sends a tick to the canvas. */
	private final Timer gameLoopTimer;

	/**
	 * Creates, but does not show, a window that holds the canvas.
	 *
	 * @param canvas the canvas to show and drive
	 */
	public GameWindow(Canvas canvas) {
		this.canvas = canvas;

		frame = new JFrame("Animation Canvas");
		frame.setSize(WIDTH, HEIGHT);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(canvas);

		gameLoopTimer = new Timer(TICK_MILLIS, canvas);
	}

	/**
	 * Shows the window, gives the canvas keyboard focus and starts the game loop.
	 */
	public void start() {
		frame.setVisible(true);
		canvas.requestFocusInWindow();
		gameLoopTimer.start();
	}

	/** Stops the game loop and closes the window. */
	public void close() {
		gameLoopTimer.stop();
		frame.dispose();
	}

	/** @return the application window */
	public JFrame getFrame() {
		return frame;
	}
}
