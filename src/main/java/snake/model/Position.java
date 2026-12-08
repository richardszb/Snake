package snake.model;

/**
 * The position of a cell on the grid, given by its row and column.
 * <p>
 * It is an immutable value class (a record): two positions with the same
 * coordinates are equal, so a position can be used directly in lists and
 * with {@code contains}, for example to check whether the snake covers a
 * given cell.
 * <p>
 * A position is not tied to a board, so it may also describe a cell outside
 * it (for example the cell in front of the snake when it is at the edge).
 * Use {@link Board#isInside(Position)} to check.
 *
 * @param row the row, counted from the top, starting at 0
 * @param col the column, counted from the left, starting at 0
 * @see Direction
 */
public record Position(int row, int col) {

    /**
     * Returns the neighboring cell in the given direction. The position
     * itself is not changed.
     *
     * @param direction the direction of the step
     * @return the neighboring position; it may be outside the board, the
     * caller has to check that
     */
    public Position step(Direction direction) {
        return new Position(row + direction.getDRow(), col + direction.getDCol());
    }

}