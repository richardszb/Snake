package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

/**
 * Tests of the {@link BoardGenerator} class: the number of stones, the
 * connectedness, the free start area and the repeatability.
 */
public class BoardGeneratorTest {

    /**
     * Counts the stones of a board.
     *
     * @param board the board
     * @return the number of cells that are not free
     */
    private static int countStones(Board board) {
        return board.getRows() * board.getCols() - board.countFree();
    }

    /** The board has exactly as many stones as requested. */
    @Test
    public void generatesExactlyTheRequestedNumberOfStones() {
        Board board = BoardGenerator.generate(15, 15, 30, new Random(1));
        assertEquals(30, countStones(board));
    }

    /** For 200 different seeds the empty cells stay connected. */
    @Test
    public void generatedBoardsAreConnectedForManySeeds() {
        for (int seed = 0; seed < 200; seed++) {
            Board board = BoardGenerator.generate(15, 15, 40, new Random(seed));
            assertTrue("seed " + seed, board.isConnected());
        }
    }

    /** For 200 different seeds the area around the center has no stone. */
    @Test
    public void startAreaStaysFreeForManySeeds() {
        for (int seed = 0; seed < 200; seed++) {
            Board board = BoardGenerator.generate(15, 15, 40, new Random(seed));
            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    Position p = new Position(r, c);
                    if (BoardGenerator.isInStartArea(board, p)) {
                        assertTrue("seed " + seed + " " + p, board.isFree(p));
                    }
                }
            }
        }
    }

    /** The same seed always gives the same board. */
    @Test
    public void sameSeedGivesSameBoard() {
        Board a = BoardGenerator.generate(12, 12, 20, new Random(7));
        Board b = BoardGenerator.generate(12, 12, 20, new Random(7));
        for (int r = 0; r < 12; r++) {
            for (int c = 0; c < 12; c++) {
                Position p = new Position(r, c);
                assertEquals(a.getTile(p), b.getTile(p));
            }
        }
    }

    /** Zero stones give a completely empty board. */
    @Test
    public void zeroStonesGivesEmptyBoard() {
        Board board = BoardGenerator.generate(10, 10, 0, new Random(1));
        assertEquals(100, board.countFree());
    }

    /** Boards with different width and height are generated correctly. */
    @Test
    public void nonSquareBoardWorks() {
        Board board = BoardGenerator.generate(10, 20, 25, new Random(3));
        assertEquals(10, board.getRows());
        assertEquals(20, board.getCols());
        assertEquals(25, countStones(board));
        assertTrue(board.isConnected());
    }

    /** A board smaller than the minimum size is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void tooSmallBoardIsRejected() {
        BoardGenerator.generate(BoardGenerator.MIN_SIZE - 1, 20, 1, new Random(1));
    }

    /** A negative number of stones is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void negativeStoneCountIsRejected() {
        BoardGenerator.generate(10, 10, -1, new Random(1));
    }

    /** More stones than cells outside the start area is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void moreStonesThanCandidateCellsIsRejected() {
        BoardGenerator.generate(10, 10, 100, new Random(1));
    }

}