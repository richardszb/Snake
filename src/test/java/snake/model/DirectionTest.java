package snake.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests of the {@link Direction} enum: the opposite directions and the
 * displacement of each direction.
 */
public class DirectionTest {

    /** Each direction has the expected opposite. */
    @Test
    public void oppositeOfEachDirection() {
        assertEquals(Direction.DOWN, Direction.UP.opposite());
        assertEquals(Direction.UP, Direction.DOWN.opposite());
        assertEquals(Direction.RIGHT, Direction.LEFT.opposite());
        assertEquals(Direction.LEFT, Direction.RIGHT.opposite());
    }

    /** Taking the opposite twice gives back the original direction. */
    @Test
    public void oppositeOfOppositeIsTheSame() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.opposite().opposite());
        }
    }

    /** The row and column changes match the screen layout (rows grow downwards). */
    @Test
    public void displacementsPointTheRightWay() {
        assertEquals(-1, Direction.UP.getDRow());
        assertEquals(1, Direction.DOWN.getDRow());
        assertEquals(-1, Direction.LEFT.getDCol());
        assertEquals(1, Direction.RIGHT.getDCol());
    }

}