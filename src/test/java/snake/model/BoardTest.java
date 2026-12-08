package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/**
 * Tests of the {@link Board} class. Boards are given as text, so the tested
 * situation is visible right in the test.
 */
public class BoardTest {

    /** A 3x4 board with one stone, shared by several tests (it is never modified). */
    private static final Board SMALL = Board.parse(List.of(
            "....",
            ".#..",
            "...."));

    /** Parsing a text gives the right size and the right tiles. */
    @Test
    public void parseReadsSizeAndTiles() {
        assertEquals(3, SMALL.getRows());
        assertEquals(4, SMALL.getCols());
        assertEquals(Tile.STONE, SMALL.getTile(new Position(1, 1)));
        assertEquals(Tile.EMPTY, SMALL.getTile(new Position(0, 0)));
    }

    /** An empty text is not a board. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsEmptyText() {
        Board.parse(List.of());
    }

    /** Rows of different lengths are rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsRaggedRows() {
        Board.parse(List.of("...", ".."));
    }

    /** A character other than stone or empty is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsUnknownCharacter() {
        Board.parse(List.of("..x"));
    }

    /** A board needs a positive size. */
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNonPositiveSize() {
        new Board(0, 5);
    }

    /** The first and last cells are inside, the cells just beyond them are not. */
    @Test
    public void isInsideChecksTheEdges() {
        assertTrue(SMALL.isInside(new Position(0, 0)));
        assertTrue(SMALL.isInside(new Position(2, 3)));
        assertFalse(SMALL.isInside(new Position(-1, 0)));
        assertFalse(SMALL.isInside(new Position(0, 4)));
        assertFalse(SMALL.isInside(new Position(3, 0)));
    }

    /** Asking for a tile outside the board is an error. */
    @Test(expected = IllegalArgumentException.class)
    public void getTileOutsideThrows() {
        SMALL.getTile(new Position(5, 5));
    }

    /** Only empty cells on the board are free. */
    @Test
    public void isFreeIsFalseForStonesAndOutside() {
        assertTrue(SMALL.isFree(new Position(0, 0)));
        assertFalse(SMALL.isFree(new Position(1, 1)));
        assertFalse(SMALL.isFree(new Position(-1, -1)));
    }

    /** The centre is the middle cell, also for even sizes. */
    @Test
    public void centerIsTheMiddleCell() {
        assertEquals(new Position(1, 2), SMALL.center());
        assertEquals(new Position(2, 2), new Board(5, 5).center());
    }

    /** Stones are not counted as free cells. */
    @Test
    public void countFreeSkipsStones() {
        assertEquals(11, SMALL.countFree());
    }

    /** A board without stones is connected. */
    @Test
    public void boardWithoutStonesIsConnected() {
        assertTrue(new Board(4, 6).isConnected());
    }

    /** A single stone in the middle does not split the board. */
    @Test
    public void boardWithOneStoneInTheMiddleIsConnected() {
        assertTrue(SMALL.isConnected());
    }

    /** A full column of stones splits the board in two. */
    @Test
    public void wallOfStonesSplitsTheBoard() {
        Board split = Board.parse(List.of(
                "..#..",
                "..#..",
                "..#.."));
        assertFalse(split.isConnected());
    }

    /** A cell enclosed by stones makes the board not connected. */
    @Test
    public void closedOffCornerIsNotConnected() {
        Board pocket = Board.parse(List.of(
                ".#...",
                "#....",
                "....."));
        assertFalse(pocket.isConnected());
    }

}