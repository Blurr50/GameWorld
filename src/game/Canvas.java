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
import java.util.LinkedList;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.Timer;

/**
 * The window and game loop for the animation.
 * <p>
 * The canvas holds a list of {@link GameObject}s, redraws them every timer
 * tick, and routes keyboard input. Pressing TAB switches which object the
 * player controls; all other keys are forwarded to the controlled object. A red
 * square fades out around an object each time it becomes the controlled one.
 */
public class Canvas extends JComponent implements ActionListener, KeyListener {

	/** Default serial version ID. */
	private static final long serialVersionUID = 1L;

	/** How much the red square's opacity drops each tick (1.0 to 0.0). */
	private static final float FADE_STEP = 0.04f;

	/** Extra pixels between the object and the red square. */
	private static final int HIGHLIGHT_PADDING = 10;

	/** The application window. */
	private JFrame frame;

	/** Timer that drives the game loop. */
	private Timer gameLoopTimer;

	/** Every object shown on the canvas. */
	private List<GameObject> gameObjectList;

	/** Index of the object the player currently controls. */
	private int highlighted = 0;

	/** Current opacity of the red square (0 means invisible). */
	private float highlightAlpha = 0f;

	/**
	 * Creates the window, starts the game loop timer and makes the window visible.
	 */
	public Canvas() {
		// TASK 1: CREATE A LIST OF CHARACTERS THAT WILL APPEAR ON THE CANVAS
		gameObjectList = new LinkedList<GameObject>();

		// TASK 2: CREATE A WINDOW FOR THE APPLICATION
		frame = new JFrame("Animation Canvas");
		frame.setSize(800, 800);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(this);

		// TASK 3: CONSTRUCT A TIMER FOR GAME LOOP
		gameLoopTimer = new Timer(25, this);
		gameLoopTimer.start();

		setFocusable(true);
		setFocusTraversalKeysEnabled(false); // lets us receive TAB
		addKeyListener(this);

		// TASK 4: MAKE THE WINDOW VISIBLE
		frame.setVisible(true);
	}

	/**
	 * Adds a game object to the canvas. The object's current direction is saved as
	 * its default direction. The first object added is the one the player controls
	 * initially.
	 *
	 * @param sprite the object to add
	 */
	public synchronized void addGameObject(GameObject sprite) {
		sprite.rememberDefaultDirection(); // direction set in the constructor is the default
		gameObjectList.add(sprite);
		if (gameObjectList.size() == 1) {
			highlightAlpha = 1f; // show who is controlled at startup
		}
	}

	/**
	 * Draws every game object, then the fading red square around the controlled
	 * object if it is still visible.
	 *
	 * @param g the graphics context to draw with
	 */
	public synchronized void paint(Graphics g) {
		for (GameObject s : gameObjectList) {
			s.draw(this, g);
		}

		if (highlightAlpha > 0f && !gameObjectList.isEmpty()) {
			GameObject s = gameObjectList.get(highlighted);
			Icon icon = s.getCurrentImage();
			int size = Math.max(icon.getIconWidth(), icon.getIconHeight()) + 2 * HIGHLIGHT_PADDING;
			int centerX = s.getX() + icon.getIconWidth() / 2;
			int centerY = s.getY() + icon.getIconHeight() / 2;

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
	public synchronized void actionPerformed(ActionEvent e) {
		GameObject controlled = gameObjectList.isEmpty() ? null : gameObjectList.get(highlighted);
		for (GameObject gameObject : gameObjectList) {
			gameObject.move(this); // move() also stops the object at the canvas edge
			if (gameObject != controlled) {
				gameObject.bounceOffBorder(this); // computer objects turn within 50px of an edge
			}
			gameObject.setImage();
		}

		// FADE THE RED SQUARE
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
	public void keyTyped(KeyEvent e) {
	}

	/**
	 * Forwards key presses (except TAB) to the controlled object.
	 *
	 * @param e the key event
	 */
	public synchronized void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_TAB) {
			return;
		}
		forwardToSelected(e, true);
	}

	/**
	 * Handles key releases. TAB switches the controlled object: the object being
	 * left returns to its default movement, the new object stops, and the red
	 * square fades in around it. Any other key is forwarded to the controlled
	 * object.
	 *
	 * @param e the key event
	 */
	public synchronized void keyReleased(KeyEvent e) {
		if (gameObjectList.isEmpty()) {
			return;
		}
		if (e.getKeyCode() == KeyEvent.VK_TAB) {
			// the object we're leaving goes back to its default movement
			gameObjectList.get(highlighted).resetToDefaultDirection();
			highlighted = (highlighted + 1) % gameObjectList.size();
			// the newly selected object stops until the player moves it
			gameObjectList.get(highlighted).setDirection(Direction.NONE);
			highlightAlpha = 1f; // restart the fade on the newly selected object
			return;
		}
		forwardToSelected(e, false);
	}

	/**
	 * Passes a key event to the controlled object if it is a {@link KeyListener}.
	 *
	 * @param e       the key event
	 * @param pressed true for a key press, false for a key release
	 */
	private void forwardToSelected(KeyEvent e, boolean pressed) {
		if (gameObjectList.isEmpty()) {
			return;
		}
		GameObject selected = gameObjectList.get(highlighted);
		if (selected instanceof KeyListener) {
			KeyListener listener = (KeyListener) selected;
			if (pressed) {
				listener.keyPressed(e);
			} else {
				listener.keyReleased(e);
			}
		}
	}
}