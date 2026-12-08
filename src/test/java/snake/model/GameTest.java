package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

/**
 * Tests of the {@link Game} class: the start, the movement, eating, the speed,
 * the time and every way the game can end. Boards are given as text and the
 * starting direction and the food are set directly, so the tests do not
 * depend on random numbers (except the ones that test the randomness).
 */
public class GameTest {

    /** An empty 5x5 board; its center is at row 2, column 2. */
    private static Board emptyBoard() {
        return Board.parse(List.of(
                ".....",
                ".....",
                ".....",
                ".....",
                "....."));
    }

    /** A game on an empty 5x5 board, starting to the right, with the food far from the snake. */
    private static Game newGame() {
        Game game = new Game(emptyBoard(), new Random(1), Direction.RIGHT);
        game.setFood(new Position(0, 0));
        return game;
    }

    /** A new game: snake of two cells in the center, no score, not over, initial speed. */
    @Test
    public void newGameStartsInTheCenterWithTwoCells() {
        Game game = newGame();
        assertEquals(new Position(2, 2), game.getSnake().getHead());
        assertEquals(2, game.getSnake().getLength());
        assertEquals(0, game.getScore());
        assertFalse(game.isOver());
        assertEquals(Game.INITIAL_DELAY_MS, game.getDelayMs());
        assertEquals(0, game.getElapsedMillis());
    }

    /** Over many games all four starting directions occur. */
    @Test
    public void startDirectionIsRandom() {
        Set<Direction> seen = EnumSet.noneOf(Direction.class);
        Random random = new Random(1);
        for (int i = 0; i < 100; i++) {
            seen.add(new Game(emptyBoard(), random).getSnake().getDirection());
        }
        assertEquals(EnumSet.allOf(Direction.class), seen);
    }

    /** The food is never on a stone or under the snake. */
    @Test
    public void foodIsNeverOnStoneOrSnake() {
        for (int seed = 0; seed < 100; seed++) {
            Game game = new Game(new Random(seed));
            Position food = game.getFood();
            assertNotNull(food);
            assertTrue("seed " + seed, game.getBoard().isFree(food));
            assertFalse("seed " + seed, game.getSnake().occupies(food));
        }
    }

    /** The default game uses a generated board of the default size and stone count. */
    @Test
    public void defaultGameHasGeneratedBoard() {
        Game game = new Game(new Random(1));
        Board board = game.getBoard();
        assertEquals(Game.DEFAULT_ROWS, board.getRows());
        assertEquals(Game.DEFAULT_COLS, board.getCols());
        assertEquals(Game.DEFAULT_STONES,
                board.getRows() * board.getCols() - board.countFree());
    }

    /** The same seed gives the same game: same direction and same food. */
    @Test
    public void sameSeedGivesSameGame() {
        Game a = new Game(new Random(5));
        Game b = new Game(new Random(5));
        assertEquals(a.getSnake().getDirection(), b.getSnake().getDirection());
        assertEquals(a.getFood(), b.getFood());
    }

    /** A snake that does not fit in the start position is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void startOnStoneIsRejected() {
        Board board = Board.parse(List.of(
                ".....",
                ".....",
                "..#..",
                ".....",
                "....."));
        new Game(board, new Random(1), Direction.RIGHT);
    }

    /** A step moves the snake one cell in its direction. */
    @Test
    public void stepMovesTheSnake() {
        Game game = newGame();
        game.step();
        assertEquals(new Position(2, 3), game.getSnake().getHead());
        assertEquals(2, game.getSnake().getLength());
    }

    /** A turn is applied in the next step. */
    @Test
    public void turnIsPassedToTheSnake() {
        Game game = newGame();
        game.turn(Direction.UP);
        game.step();
        assertEquals(new Position(1, 2), game.getSnake().getHead());
    }

    /** Every successful step adds the current delay to the elapsed time. */
    @Test
    public void stepAddsDelayToElapsedTime() {
        Game game = newGame();
        game.step();
        game.step();
        assertEquals(2L * Game.INITIAL_DELAY_MS, game.getElapsedMillis());
    }

    /** Eating makes the snake longer, raises the score and puts out new food. */
    @Test
    public void eatingFoodGrowsSnakeAndScores() {
        Game game = newGame();
        game.setFood(new Position(2, 3));
        game.step();
        assertEquals(3, game.getSnake().getLength());
        assertEquals(1, game.getScore());
        assertNotNull(game.getFood());
        assertFalse(game.getSnake().occupies(game.getFood()));
    }

    /** Eating makes the snake faster: the delay becomes shorter. */
    @Test
    public void eatingMakesTheGameFaster() {
        Game game = newGame();
        game.setFood(new Position(2, 3));
        game.step();
        assertEquals(Game.INITIAL_DELAY_MS - Game.SPEEDUP_MS, game.getDelayMs());
    }

    /** However much the snake eats, the delay never goes below the minimum. */
    @Test
    public void delayNeverGoesBelowMinimum() {
        Board wide = Board.parse(List.of(
                ".".repeat(80),
                ".".repeat(80),
                ".".repeat(80)));
        Game game = new Game(wide, new Random(1), Direction.RIGHT);
        for (int i = 0; i < 30; i++) {
            game.setFood(game.getSnake().nextHead());
            game.step();
        }
        assertEquals(30, game.getScore());
        assertEquals(Game.MIN_DELAY_MS, game.getDelayMs());
    }

    /** Running into a stone ends the game, and the snake stays where it was. */
    @Test
    public void hittingStoneEndsTheGame() {
        Board board = Board.parse(List.of(
                ".....",
                ".....",
                "...#.",
                ".....",
                "....."));
        Game game = new Game(board, new Random(1), Direction.RIGHT);
        game.setFood(new Position(0, 0));
        game.step();
        assertTrue(game.isOver());
        assertEquals(new Position(2, 2), game.getSnake().getHead());
    }

    /** Running off the edge of the board ends the game. */
    @Test
    public void hittingEdgeEndsTheGame() {
        Game game = newGame();
        game.step();
        game.step();
        assertFalse(game.isOver());
        game.step();
        assertTrue(game.isOver());
    }

    /** Running into its own body ends the game. */
    @Test
    public void hittingItselfEndsTheGame() {
        Board board = Board.parse(List.of(
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                "......."));
        Game game = new Game(board, new Random(1), Direction.RIGHT);
        for (int i = 0; i < 3; i++) {
            game.setFood(game.getSnake().nextHead());
            game.step();
        }
        game.setFood(new Position(0, 0));
        game.turn(Direction.DOWN);
        game.step();
        game.turn(Direction.LEFT);
        game.step();
        game.turn(Direction.UP);
        game.step();
        assertTrue(game.isOver());
    }

    /** After the end of the game, steps and turns change nothing. */
    @Test
    public void afterGameOverStepAndTurnDoNothing() {
        Game game = newGame();
        game.step();
        game.step();
        game.step();
        assertTrue(game.isOver());
        Position head = game.getSnake().getHead();
        long elapsed = game.getElapsedMillis();
        game.turn(Direction.UP);
        game.step();
        assertEquals(head, game.getSnake().getHead());
        assertEquals(elapsed, game.getElapsedMillis());
    }

    /** When the snake fills the board there is no more food and the game ends. */
    @Test
    public void gameEndsWhenBoardIsFull() {
        Board tiny = Board.parse(List.of("..."));
        Game game = new Game(tiny, new Random(1), Direction.RIGHT);
        assertEquals(new Position(0, 2), game.getFood());
        game.step();
        assertEquals(1, game.getScore());
        assertNull(game.getFood());
        assertTrue(game.isOver());
    }

}