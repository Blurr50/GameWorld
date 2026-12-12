package game;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * The drawing surface and game logic for the animation.
 * <p>
 * The canvas holds a list of {@link GameObject}s and, each time it receives a
 * timer tick ({@link #actionPerformed(ActionEvent)}), moves and redraws them.
 * It also routes keyboard input: TAB switches which object the player controls,
 * and every other key is forwarded to the controlled object. A red square fades
 * out around an object each time it becomes the controlled one.
 * <p>
 * The canvas does not create a window or a timer; see {@link GameWindow}. All
 * of its methods are meant to be called on the Swing event thread.
 */
public class Canvas extends JComponent implements ActionListener, KeyListener {

	/** Default serial version ID. */
	private static final long serialVersionUID = 1L;

	/** How much the red square's opacity drops each tick (1.0 to 0.0). */
	private static final float FADE_STEP = 0.04f;

	/** Extra pixels between the object and the red square. */
	private static final int HIGHLIGHT_PADDING = 10;

	/** Every object shown on the canvas. */
	private final transient List<GameObject> gameObjectList = new ArrayList<GameObject>();

	/** Index of the object the player currently controls. */
	private int highlighted = 0;

	/** Current opacity of the red square (0 means invisible). */
	private float highlightAlpha = 0f;

	/**
	 * Creates an empty canvas that can receive keyboard focus (including the TAB
	 * key, which Swing would otherwise use to move focus).
	 */
	public Canvas() {
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);
		addKeyListener(this);
	}

	/**
	 * Adds a game object to the canvas. The first object added is the one the
	 * player controls initially, and gets the red square.
	 *
	 * @param sprite the object to add
	 */
	public void addGameObject(GameObject sprite) {
		gameObjectList.add(sprite);
		if (gameObjectList.size() == 1) {
			highlightAlpha = 1f;
		}
	}

	/**
	 * @return the object the player currently controls, or {@code null} if the
	 *         canvas is empty
	 */
	public GameObject getControlledObject() {
		return gameObjectList.isEmpty() ? null : gameObjectList.get(highlighted);
	}

	/**
	 * @return the current opacity of the red square, from 1.0 (just shown) to 0.0
	 *         (gone)
	 */
	public float getHighlightAlpha() {
		return highlightAlpha;
	}

	/**
	 * Draws every game object, then the fading red square around the controlled
	 * object if it is still visible.
	 *
	 * @param g the graphics context to draw with
	 */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		for (GameObject s : gameObjectList) {
			s.draw(this, g);
		}

		GameObject controlled = getControlledObject();
		if (highlightAlpha > 0f && controlled != null) {
			Icon icon = controlled.getCurrentImage();
			int size = Math.max(icon.getIconWidth(), icon.getIconHeight()) + 2 * HIGHLIGHT_PADDING;
			int centerX = controlled.getX() + icon.getIconWidth() / 2;
			int centerY = controlled.getY() + icon.getIconHeight() / 2;

			Graphics2D g2 = (Graphics2D) g.create();
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, highlightAlpha));
			g2.setColor(Color.RED);
			g2.setStroke(new BasicStroke(4));
			g2.drawRect(centerX - size / 2, centerY - size / 2, size, size);
			g2.dispose();
		}
	}

	/**
	 * Called every timer tick. Moves each object, turns the computer-controlled
	 * objects that are near a border (the player's object is instead stopped at the
	 * canvas edge by its own move method), updates images, fades the red square and
	 * repaints.
	 *
	 * @param e the timer event
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		GameObject controlled = getControlledObject();
		for (GameObject gameObject : gameObjectList) {
			gameObject.move(this);
			if (gameObject != controlled) {
				gameObject.bounceOffBorder(this);
			}
			gameObject.setImage();
		}

		if (highlightAlpha > 0f) {
			highlightAlpha = Math.max(0f, highlightAlpha - FADE_STEP);
		}
		repaint();
	}

	/**
	 * Not used.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyTyped(KeyEvent e) {
	}

	/**
	 * Forwards key presses (except TAB) to the controlled object.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyPressed(KeyEvent e) {
		GameObject controlled = getControlledObject();
		if (controlled != null && e.getKeyCode() != KeyEvent.VK_TAB) {
			controlled.keyPressed(e);
		}
	}

	/**
	 * Handles key releases. TAB switches the controlled object: the object being
	 * left returns to its default movement, the new object stops, and the red
	 * square fades in around it. Any other key is forwarded to the controlled
	 * object.
	 *
	 * @param e the key event
	 */
	@Override
	public void keyReleased(KeyEvent e) {
		GameObject controlled = getControlledObject();
		if (controlled == null) {
			return;
		}
		if (e.getKeyCode() == KeyEvent.VK_TAB) {
			controlled.resetToDefaultDirection();
			highlighted = (highlighted + 1) % gameObjectList.size();
			gameObjectList.get(highlighted).stop();
			highlightAlpha = 1f;
		} else {
			controlled.keyReleased(e);
		}
	}
}
