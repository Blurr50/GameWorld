package testing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import game.Direction;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Tests for the {@link Direction} constants. */
class DirectionTest {

	@Test
	void noneIsZeroSoUninitializedDirectionsAreStopped() {
		assertEquals(0, Direction.NONE);
	}

	@Test
	void allDirectionConstantsAreDistinct() {
		Set<Integer> values = new HashSet<Integer>();
		values.add(Direction.NONE);
		values.add(Direction.UP);
		values.add(Direction.LEFT);
		values.add(Direction.DOWN);
		values.add(Direction.RIGHT);
		assertEquals(5, values.size());
	}

	@Test
	void upAndDownDiffer() {
		assertNotEquals(Direction.UP, Direction.DOWN);
	}
}
