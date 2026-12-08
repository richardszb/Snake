package snake.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * The rattlesnake: its body, its direction and its movement.
 * <p>
 * The body is a queue of cells, the head first and the tail (the rattle) last.
 * A new snake is two cells long: the head and the cell behind it. In one
 * step a new head is added in front of the old one and, unless the snake
 * grows, the last cell is removed, so the whole snake appears to move
 * forward by one cell. When the snake eats, the tail stays and the snake
 * becomes one cell longer.
 * <p>
 * The turning is buffered. {@link #turn(Direction)} only puts the wanted
 * direction into a small queue; {@link #move(boolean)} takes one direction
 * from the queue in every step. This way several quick key presses between
 * two steps are not lost: they are carried out one after the other, in the
 * following steps. A direction that is the same as, or the opposite of, the
 * previous one in the queue is ignored, so the snake can never turn back
 * into its own neck.
 * <p>
 * The class does not know the board or the food. It does not check the
 * collisions with stones or the edge either; the game does that using
 * {@link #nextHead()}, and asks {@link #wouldHitItself(boolean)} for the
 * collision with the snake's own body.
 *
 * @see Direction
 * @see Position
 */
public class Rattlesnake {

    /** The most turns that can wait in the queue. */
    public static final int MAX_QUEUED_TURNS = 3;

    private final Deque<Position> body = new ArrayDeque<>();
    private final Deque<Direction> turns = new ArrayDeque<>();
    private Direction direction;

    /**
     * Creates a snake of two cells: the head at the given position and the
     * tail directly behind it.
     *
     * @param head the position of the head
     * @param direction the direction in which the snake moves; the tail is
     * placed on the opposite side of the head
     */
    public Rattlesnake(Position head, Direction direction) {
        body.addLast(head);
        body.addLast(head.step(direction.opposite()));
        this.direction = direction;
    }

    /**
     * Returns the cell of the head.
     *
     * @return the position of the head
     */
    public Position getHead() {
        return body.peekFirst();
    }

    /**
     * Returns the cell of the tail (the rattle).
     *
     * @return the position of the last body cell
     */
    public Position getTail() {
        return body.peekLast();
    }

    /**
     * Returns the length of the snake.
     *
     * @return the number of cells of the body, at least 2
     */
    public int getLength() {
        return body.size();
    }

    /**
     * Returns the direction of the last step (or the starting direction if
     * the snake has not moved yet). A direction asked for with
     * {@link #turn(Direction)} is not visible here until its step.
     *
     * @return the direction in which the snake last moved
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Returns a snapshot of the body. Later steps of the snake do not
     * change the returned list.
     *
     * @return the cells of the body, the head first and the tail last
     */
    public List<Position> getBody() {
        return List.copyOf(body);
    }

    /**
     * Tells whether the snake covers a cell.
     *
     * @param position the position to check
     * @return {@code true} if any cell of the body is at the position
     */
    public boolean occupies(Position position) {
        return body.contains(position);
    }

    /**
     * Asks the snake to turn. The direction is added to the queue of turns
     * and is used in one of the following steps, in the order of asking. It
     * is ignored if it is the same as, or the opposite of, the last wanted
     * direction (the snake cannot reverse), or if
     * {@link #MAX_QUEUED_TURNS} turns are already waiting.
     *
     * @param newDirection the wanted direction
     */
    public void turn(Direction newDirection) {
        Direction last = turns.isEmpty() ? direction : turns.peekLast();
        if (newDirection == last || newDirection == last.opposite()
                || turns.size() >= MAX_QUEUED_TURNS) {
            return;
        }
        turns.addLast(newDirection);
    }

    /**
     * Returns the cell the head would enter in the next step.
     *
     * @return the neighbor of the head in the direction of the next step; it
     * may be outside the board or on a stone, the caller has to check that
     */
    public Position nextHead() {
        return getHead().step(turns.isEmpty() ? direction : turns.peekFirst());
    }

    /**
     * Tells whether the next step would run into the snake itself. The cell
     * of the tail does not count when the snake does not grow, because the
     * tail moves away from it in the same step.
     *
     * @param grows {@code true} if the snake eats in this step and so keeps
     * its tail
     * @return {@code true} if the cell of the next head is part of the body
     */
    public boolean wouldHitItself(boolean grows) {
        Position next = nextHead();
        if (!body.contains(next)) {
            return false;
        }
        return grows || !next.equals(getTail());
    }

    /**
     * Moves the snake one cell. If a turn is waiting in the queue, the
     * snake takes the first one; otherwise it goes on in the same
     * direction. The collisions are not checked here, see
     * {@link #wouldHitItself(boolean)}.
     *
     * @param grows {@code true} if the snake eats in this step: the tail
     * stays and the snake becomes one cell longer
     */
    public void move(boolean grows) {
        if (!turns.isEmpty()) {
            direction = turns.pollFirst();
        }
        body.addFirst(getHead().step(direction));
        if (!grows) {
            body.removeLast();
        }
    }

}