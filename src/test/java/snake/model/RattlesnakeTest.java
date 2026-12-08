package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/**
 * Tests of the {@link Rattlesnake} class: the starting state, the movement,
 * the growing, the turning rules and the collision with the snake itself.
 */
public class RattlesnakeTest {

    /** A new snake moving to the right, with its head at row 5, column 5. */
    private static Rattlesnake newSnake() {
        return new Rattlesnake(new Position(5, 5), Direction.RIGHT);
    }

    /** A new snake is two cells long: the head and the tail behind it. */
    @Test
    public void newSnakeHasHeadAndTail() {
        Rattlesnake snake = newSnake();
        assertEquals(2, snake.getLength());
        assertEquals(new Position(5, 5), snake.getHead());
        assertEquals(new Position(5, 4), snake.getTail());
        assertEquals(Direction.RIGHT, snake.getDirection());
    }

    /** A step without eating keeps the length and shifts the whole body. */
    @Test
    public void moveWithoutGrowingKeepsLengthAndShiftsBody() {
        Rattlesnake snake = newSnake();
        snake.move(false);
        assertEquals(List.of(new Position(5, 6), new Position(5, 5)), snake.getBody());
    }

    /** A step with eating keeps the tail, so the snake becomes longer. */
    @Test
    public void moveWithGrowingExtendsTheSnake() {
        Rattlesnake snake = newSnake();
        snake.move(true);
        assertEquals(3, snake.getLength());
        assertEquals(List.of(new Position(5, 6), new Position(5, 5), new Position(5, 4)),
                snake.getBody());
    }

    /** A turn takes effect in the next step. */
    @Test
    public void turnChangesDirectionOnNextMove() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.UP);
        snake.move(false);
        assertEquals(Direction.UP, snake.getDirection());
        assertEquals(new Position(4, 5), snake.getHead());
    }

    /** Before the step the direction of the last step is still reported. */
    @Test
    public void turnDoesNotChangeDirectionBeforeMove() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.DOWN);
        assertEquals(Direction.RIGHT, snake.getDirection());
    }

    /** The snake cannot reverse: a turn into the opposite direction is ignored. */
    @Test
    public void turnToOppositeIsIgnored() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.LEFT);
        snake.move(false);
        assertEquals(Direction.RIGHT, snake.getDirection());
        assertEquals(new Position(5, 6), snake.getHead());
    }

    /** Two quick turns between steps are both executed, one in each of the next steps. */
    @Test
    public void quickTurnsAreExecutedOneByOne() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.UP);
        snake.turn(Direction.LEFT);
        snake.move(false);
        assertEquals(new Position(4, 5), snake.getHead());
        snake.move(false);
        assertEquals(new Position(4, 4), snake.getHead());
    }

    /** A turn opposite to the last wanted one cannot turn the snake back into itself. */
    @Test
    public void turnOppositeToLastQueuedIsIgnored() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.UP);
        snake.turn(Direction.DOWN);
        snake.move(false);
        snake.move(false);
        assertEquals(new Position(3, 5), snake.getHead());
    }

    /** Only a few turns wait in the queue, the rest are ignored. */
    @Test
    public void queueHoldsAtMostMaxQueuedTurns() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.UP);
        snake.turn(Direction.LEFT);
        snake.turn(Direction.DOWN);
        snake.turn(Direction.RIGHT);
        for (int i = 0; i < 4; i++) {
            snake.move(false);
        }
        assertEquals(Rattlesnake.MAX_QUEUED_TURNS, 3);
        assertEquals(new Position(6, 4), snake.getHead());
    }

    /** The next head follows the wanted direction. */
    @Test
    public void nextHeadFollowsWantedDirection() {
        Rattlesnake snake = newSnake();
        assertEquals(new Position(5, 6), snake.nextHead());
        snake.turn(Direction.DOWN);
        assertEquals(new Position(6, 5), snake.nextHead());
    }

    /** The head and the tail are covered, a cell in front of the head is not. */
    @Test
    public void occupiesCoversTheBodyOnly() {
        Rattlesnake snake = newSnake();
        assertTrue(snake.occupies(new Position(5, 5)));
        assertTrue(snake.occupies(new Position(5, 4)));
        assertFalse(snake.occupies(new Position(5, 6)));
    }

    /** A step onto a free cell is not a collision with the snake. */
    @Test
    public void wouldHitItselfIsFalseOnFreeCell() {
        Rattlesnake snake = newSnake();
        assertFalse(snake.wouldHitItself(false));
        assertFalse(snake.wouldHitItself(true));
    }

    /** Turning back into the body is a collision, whether the snake grows or not. */
    @Test
    public void wouldHitItselfWhenTurningIntoBody() {
        Rattlesnake snake = newSnake();
        snake.move(true);
        snake.move(true);
        snake.move(true);
        snake.turn(Direction.DOWN);
        snake.move(true);
        snake.turn(Direction.LEFT);
        snake.move(true);
        snake.turn(Direction.UP);
        assertTrue(snake.wouldHitItself(false));
        assertTrue(snake.wouldHitItself(true));
    }

    /** The cell of the tail is free if the snake does not grow, as the tail moves away. */
    @Test
    public void tailCellIsFreeWhenNotGrowing() {
        Rattlesnake snake = newSnake();
        snake.turn(Direction.DOWN);
        snake.move(true);
        snake.turn(Direction.LEFT);
        snake.move(true);
        snake.turn(Direction.UP);
        assertEquals(new Position(5, 4), snake.getTail());
        assertEquals(new Position(5, 4), snake.nextHead());
        assertFalse(snake.wouldHitItself(false));
        assertTrue(snake.wouldHitItself(true));
    }

    /** The returned body is a snapshot: later steps do not change it. */
    @Test
    public void getBodyIsACopy() {
        Rattlesnake snake = newSnake();
        List<Position> before = snake.getBody();
        snake.move(false);
        assertEquals(2, before.size());
        assertEquals(new Position(5, 5), before.get(0));
    }

}