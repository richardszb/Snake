package snake.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates a random desert for the game.
 * <p>
 * The algorithm:
 * <ol>
 * <li>All cells outside the start area are collected and shuffled.</li>
 * <li>The cells are tried one by one: a stone is put on the cell and the
 * board is checked with {@link Board#isConnected()}.</li>
 * <li>If the empty cells are still connected, the stone stays. Otherwise it
 * would have closed off an area, so it is taken back.</li>
 * <li>This continues until the requested number of stones is placed.</li>
 * </ol>
 * The result is a board where the snake can reach every empty cell. The
 * square around the center, where the snake starts, always stays free, so
 * the snake can set off in any direction.
 * <p>
 * The source of randomness is a parameter, so a seeded {@link Random} gives
 * the same board every time; the tests rely on this.
 *
 * @see Board#isConnected()
 */
public final class BoardGenerator {

    /**
     * Cells whose row and column are both within this distance of the
     * center stay free of stones.
     */
    public static final int START_CLEAR_RADIUS = 2;

    /** The smallest allowed side of a generated board. */
    public static final int MIN_SIZE = 2 * START_CLEAR_RADIUS + 3;

    /**
     * The class has only static methods.
     */
    private BoardGenerator() {
    }

    /**
     * Generates a board with exactly the given number of stones.
     *
     * @param rows the number of rows, at least {@link #MIN_SIZE}
     * @param cols the number of columns, at least {@link #MIN_SIZE}
     * @param stoneCount the number of stones, not negative
     * @param random the source of randomness; a seeded one makes the result
     * repeatable
     * @return a board whose empty cells are connected and whose start area
     * is free
     * @throws IllegalArgumentException if the size is too small, the stone
     * count is negative or there are more stones than cells outside the
     * start area
     * @throws IllegalStateException if that many stones cannot be placed
     * without closing off an area
     */
    public static Board generate(int rows, int cols, int stoneCount, Random random) {
        if (rows < MIN_SIZE || cols < MIN_SIZE) {
            throw new IllegalArgumentException("The board is too small: " + rows + "x" + cols);
        }
        if (stoneCount < 0) {
            throw new IllegalArgumentException("Negative stone count: " + stoneCount);
        }
        Board board = new Board(rows, cols);
        List<Position> candidates = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position position = new Position(r, c);
                if (!isInStartArea(board, position)) {
                    candidates.add(position);
                }
            }
        }
        if (stoneCount > candidates.size()) {
            throw new IllegalArgumentException("Too many stones: " + stoneCount);
        }
        Collections.shuffle(candidates, random);
        int placed = 0;
        for (Position position : candidates) {
            if (placed == stoneCount) {
                break;
            }
            board.setTile(position, Tile.STONE);
            if (board.isConnected()) {
                placed++;
            } else {
                board.setTile(position, Tile.EMPTY);
            }
        }
        if (placed < stoneCount) {
            throw new IllegalStateException("Could not place " + stoneCount + " stones");
        }
        return board;
    }

    /**
     * Tells whether a position is in the always-free area around the centre
     * of the board.
     *
     * @param board the board; its center is used
     * @param position the position to check
     * @return {@code true} if the position is within
     * {@link #START_CLEAR_RADIUS} of the center in both row and column
     */
    public static boolean isInStartArea(Board board, Position position) {
        Position center = board.center();
        return Math.abs(position.row() - center.row()) <= START_CLEAR_RADIUS
                && Math.abs(position.col() - center.col()) <= START_CLEAR_RADIUS;
    }

}