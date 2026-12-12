package testing;

import game.Canvas;
import game.GameObject;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.Icon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assumptions;

/**
 * Helpers shared by the test classes: stub icons and game objects that do not
 * need any image files, plus small utilities for building key events and
 * creating a {@link Canvas}.
 */
public final class TestSupport {

	/** Width and height of every {@link StubIcon} used in the tests. */
	public static final int ICON_SIZE = 50;

	/** Source component used for synthetic key events. */
	private static final Component KEY_SOURCE = new JPanel();

	private TestSupport() {
	}

	/**
	 * An icon with a fixed size that records how it was painted. Using it means the
	 * tests do not depend on the real image files.
	 */
	public static class StubIcon implements Icon {
		private final int width;
		private final int height;
		public final AtomicInteger paintCount = new AtomicInteger();
		public volatile int lastX = Integer.MIN_VALUE;
		public volatile int lastY = Integer.MIN_VALUE;

		public StubIcon(int width, int height) {
			this.width = width;
			this.height = height;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			lastX = x;
			lastY = y;
			paintCount.incrementAndGet();
		}

		@Override
		public int getIconWidth() {
			return width;
		}

		@Override
		public int getIconHeight() {
			return height;
		}
	}

	/**
	 * A minimal {@link GameObject} with one stub image. It counts calls to
	 * {@code move} and {@code setImage} and exposes the protected
	 * {@code getBounceDirection} method.
	 */
	public static class StubGameObject extends GameObject {
		public final AtomicInteger moveCalls = new AtomicInteger();
		public final AtomicInteger setImageCalls = new AtomicInteger();

		public StubGameObject(int x, int y) {
			super(x, y);
			imageList = new LinkedList<Icon>();
			imageList.add(new StubIcon(ICON_SIZE, ICON_SIZE));
		}

		public StubGameObject(int x, int y, int direction) {
			this(x, y);
			setDirection(direction);
		}

		@Override
		public void move(Canvas c) {
			moveCalls.incrementAndGet();
		}

		@Override
		public void setImage() {
			setImageCalls.incrementAndGet();
		}

		/** Exposes the protected hook for testing. */
		public int bounceDirection(int current) {
			return getBounceDirection(current);
		}
	}

	/** A {@link StubGameObject} that also records the key events it receives. */
	public static class StubKeyGameObject extends StubGameObject implements KeyListener {
		public final List<Integer> pressed = new CopyOnWriteArrayList<Integer>();
		public final List<Integer> released = new CopyOnWriteArrayList<Integer>();

		public StubKeyGameObject(int x, int y) {
			super(x, y);
		}

		public StubKeyGameObject(int x, int y, int direction) {
			super(x, y, direction);
		}

		@Override
		public void keyTyped(KeyEvent e) {
		}

		@Override
		public void keyPressed(KeyEvent e) {
			pressed.add(e.getKeyCode());
		}

		@Override
		public void keyReleased(KeyEvent e) {
			released.add(e.getKeyCode());
		}
	}

	/**
	 * Replaces every image in the list with a stub icon of size {@link #ICON_SIZE}.
	 */
	public static void replaceImages(List<Icon> images) {
		for (int i = 0; i < images.size(); i++) {
			images.set(i, new StubIcon(ICON_SIZE, ICON_SIZE));
		}
	}

	/** A lightweight component of the given size (works without a display). */
	public static JPanel panel(int width, int height) {
		JPanel p = new JPanel();
		p.setSize(width, height);
		return p;
	}

	/** Builds a key-pressed event for the given key code. */
	public static KeyEvent pressed(int keyCode) {
		return new KeyEvent(KEY_SOURCE, KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, keyCode,
				KeyEvent.CHAR_UNDEFINED);
	}

	/** Builds a key-released event for the given key code. */
	public static KeyEvent released(int keyCode) {
		return new KeyEvent(KEY_SOURCE, KeyEvent.KEY_RELEASED, System.currentTimeMillis(), 0, keyCode,
				KeyEvent.CHAR_UNDEFINED);
	}

	/**
	 * Skips the current test when there is no display (Canvas opens a real window).
	 */
	public static void assumeDisplay() {
		Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
				"Canvas opens a JFrame, so this test needs a display");
	}

	/** Closes the window that holds the canvas, if any. */
	public static void closeCanvas(Canvas canvas) {
		if (canvas != null) {
			Window w = SwingUtilities.getWindowAncestor(canvas);
			if (w != null) {
				w.dispose();
			}
		}
	}
}