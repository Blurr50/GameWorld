package testing;

import game.Direction;
import game.GameObject;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.JPanel;
import org.junit.jupiter.api.Assumptions;

/**
 * Helpers shared by the test classes: stub icons and game objects that do not
 * need any image files, plus small utilities for building key events and
 * components of a known size.
 */
public final class TestSupport {

	/** Width and height of every {@link StubIcon} used in the tests. */
	public static final int ICON_SIZE = 50;

	/** Every direction an object can move in (everything except NONE). */
	public static final Direction[] ALL_DIRECTIONS = { Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT };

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
		public int paintCount = 0;
		public int lastX = Integer.MIN_VALUE;
		public int lastY = Integer.MIN_VALUE;

		public StubIcon(int width, int height) {
			this.width = width;
			this.height = height;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			lastX = x;
			lastY = y;
			paintCount++;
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
	 * A concrete {@link GameObject} with a distinct 50x50 stub icon for each of the
	 * four directions. It behaves exactly like the real class; it just lets tests
	 * choose the default and allowed directions and exposes the protected members.
	 */
	public static class StubGameObject extends GameObject {
		/** The stub icon used for each direction. */
		public final Map<Direction, StubIcon> icons = new EnumMap<Direction, StubIcon>(Direction.class);

		/** A stationary object that can be steered in every direction. */
		public StubGameObject(int x, int y) {
			this(x, y, Direction.NONE);
		}

		/** An object that can be steered in every direction. */
		public StubGameObject(int x, int y, Direction defaultDirection) {
			this(x, y, defaultDirection, ALL_DIRECTIONS);
		}

		/** An object that can only be steered in the given directions. */
		public StubGameObject(int x, int y, Direction defaultDirection, Direction[] allowed) {
			super(x, y, defaultDirection, allowed);
			for (Direction d : ALL_DIRECTIONS) {
				StubIcon icon = new StubIcon(ICON_SIZE, ICON_SIZE);
				icons.put(d, icon);
				addImage(d, icon);
			}
		}

		/** Exposes the protected {@code addImage} method. */
		public void replaceImage(Direction d, Icon icon) {
			addImage(d, icon);
		}

		/** Exposes the protected bounce hook. */
		public Direction bounceDirection(Direction current) {
			return getBounceDirection(current);
		}
	}

	/**
	 * A {@link StubGameObject} for testing the canvas: it counts game loop calls
	 * (without moving) and records the key events it receives.
	 */
	public static class RecordingGameObject extends StubGameObject {
		public int moveCalls = 0;
		public int setImageCalls = 0;
		public final List<Integer> pressed = new ArrayList<Integer>();
		public final List<Integer> released = new ArrayList<Integer>();

		public RecordingGameObject(int x, int y) {
			super(x, y);
		}

		public RecordingGameObject(int x, int y, Direction defaultDirection) {
			super(x, y, defaultDirection);
		}

		@Override
		public void move(Component bounds) {
			moveCalls++;
		}

		@Override
		public void setImage() {
			setImageCalls++;
			super.setImage();
		}

		@Override
		public void keyPressed(KeyEvent e) {
			pressed.add(e.getKeyCode());
			super.keyPressed(e);
		}

		@Override
		public void keyReleased(KeyEvent e) {
			released.add(e.getKeyCode());
			super.keyReleased(e);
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
	 * Skips the current test when there is no display (a real window is needed).
	 */
	public static void assumeDisplay() {
		Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "this test opens a real window");
	}
}
