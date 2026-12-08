package snake.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests of the {@link Position} record: stepping and equality.
 */
public class PositionTest {

    /** A step moves exactly one cell in each of the four directions. */
    @Test
    public void stepMovesOneCellInEachDirection() {
        Position p = new Position(5, 5);
        assertEquals(new Position(4, 5), p.step(Direction.UP));
        assertEquals(new Position(6, 5), p.step(Direction.DOWN));
        assertEquals(new Position(5, 4), p.step(Direction.LEFT));
        assertEquals(new Position(5, 6), p.step(Direction.RIGHT));
    }

    /** A position does not know the board, so a step may go outside it. */
    @Test
    public void stepCanLeaveTheBoard() {
        assertEquals(new Position(-1, 0), new Position(0, 0).step(Direction.UP));
    }

    /** Positions with the same row and column are equal and have the same hash code. */
    @Test
    public void positionsWithSameCoordinatesAreEqual() {
        assertEquals(new Position(2, 3), new Position(2, 3));
        assertEquals(new Position(2, 3).hashCode(), new Position(2, 3).hashCode());
    }

}