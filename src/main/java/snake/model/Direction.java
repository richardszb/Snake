package snake.model;

/**
 * The four directions in which the snake can move on the grid.
 * <p>
 * Every direction is described by the displacement it causes in one step:
 * {@code dRow} for the row and {@code dCol} for the column. Rows grow
 * downwards and columns grow to the right, so for example {@link #UP} has a
 * {@code dRow} of -1 and a {@code dCol} of 0.
 * <p>
 * The model knows nothing about the keyboard: the view translates the
 * W/A/S/D and arrow keys into these values.
 *
 * @see Position#step(Direction)
 */
public enum Direction {
    /** One row up (towards the top of the board). */
    UP(-1, 0),
    /** One row down (towards the bottom of the board). */
    DOWN(1, 0),
    /** One column to the left. */
    LEFT(0, -1),
    /** One column to the right. */
    RIGHT(0, 1);

    private final int dRow;
    private final int dCol;

    /**
     * Creates a direction with the given displacement.
     *
     * @param dRow the change of the row in one step
     * @param dCol the change of the column in one step
     */
    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    /**
     * Returns the change of the row in one step.
     *
     * @return -1, 0 or 1 (rows grow downwards)
     */
    public int getDRow() {
        return dRow;
    }

    /**
     * Returns the change of the column in one step.
     *
     * @return -1, 0 or 1 (columns grow to the right)
     */
    public int getDCol() {
        return dCol;
    }

    /**
     * Returns the opposite direction. The snake may not turn into the
     * opposite of its current direction, because that would mean running
     * straight into its own neck.
     *
     * @return the opposite direction, for example {@link #LEFT} for
     * {@link #RIGHT}
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

}