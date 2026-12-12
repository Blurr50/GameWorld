package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import game.Direction;
import java.awt.event.KeyEvent;
import org.junit.jupiter.api.Test;

/** Tests for the {@link Direction} enum. */
class DirectionTest {

	@Test
	void hasExactlyFiveValues() {
		assertEquals(5, Direction.values().length);
	}

	@Test
	void stepsPointTheWayTheNamesSay() {
		assertEquals(0, Direction.NONE.getDx());
		assertEquals(0, Direction.NONE.getDy());
		assertEquals(0, Direction.UP.getDx());
		assertEquals(-1, Direction.UP.getDy());
		assertEquals(0, Direction.DOWN.getDx());
		assertEquals(1, Direction.DOWN.getDy());
		assertEquals(-1, Direction.LEFT.getDx());
		assertEquals(0, Direction.LEFT.getDy());
		assertEquals(1, Direction.RIGHT.getDx());
		assertEquals(0, Direction.RIGHT.getDy());
	}

	@Test
	void oppositeReversesEachDirection() {
		assertEquals(Direction.DOWN, Direction.UP.opposite());
		assertEquals(Direction.UP, Direction.DOWN.opposite());
		assertEquals(Direction.RIGHT, Direction.LEFT.opposite());
		assertEquals(Direction.LEFT, Direction.RIGHT.opposite());
		assertEquals(Direction.NONE, Direction.NONE.opposite());
	}

	@Test
	void oppositeOfOppositeIsTheOriginal() {
		for (Direction d : Direction.values()) {
			assertEquals(d, d.opposite().opposite());
		}
	}

	@Test
	void clockwiseTurnsQuarterTurnsAsSeenOnScreen() {
		assertEquals(Direction.RIGHT, Direction.UP.clockwise());
		assertEquals(Direction.DOWN, Direction.RIGHT.clockwise());
		assertEquals(Direction.LEFT, Direction.DOWN.clockwise());
		assertEquals(Direction.UP, Direction.LEFT.clockwise());
		assertEquals(Direction.NONE, Direction.NONE.clockwise());
	}

	@Test
	void fourClockwiseTurnsReturnToTheStart() {
		for (Direction d : Direction.values()) {
			assertEquals(d, d.clockwise().clockwise().clockwise().clockwise());
		}
	}

	@Test
	void twoClockwiseTurnsEqualOpposite() {
		for (Direction d : Direction.values()) {
			assertEquals(d.opposite(), d.clockwise().clockwise());
		}
	}

	@Test
	void arrowKeysMapToTheirDirections() {
		assertEquals(Direction.UP, Direction.fromKeyCode(KeyEvent.VK_UP));
		assertEquals(Direction.DOWN, Direction.fromKeyCode(KeyEvent.VK_DOWN));
		assertEquals(Direction.LEFT, Direction.fromKeyCode(KeyEvent.VK_LEFT));
		assertEquals(Direction.RIGHT, Direction.fromKeyCode(KeyEvent.VK_RIGHT));
	}

	@Test
	void otherKeysMapToNull() {
		assertNull(Direction.fromKeyCode(KeyEvent.VK_TAB));
		assertNull(Direction.fromKeyCode(KeyEvent.VK_A));
		assertNull(Direction.fromKeyCode(KeyEvent.VK_SHIFT));
	}
}
