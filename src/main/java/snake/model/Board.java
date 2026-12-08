package snake.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * The desert: a grid of {@code rows x cols} cells, each of which is a stone
 * or empty.
 * <p>
 * The board only describes the terrain. It knows nothing about the snake,
 * the food or the score; those belong to the game. A board is created either
 * empty ({@link #Board(int, int)}), from text ({@link #parse(List)}, handy
 * in tests) or by the {@link BoardGenerator}. After the generation its
 * stones do not change.
 * <p>
 * Cells are addressed with a {@link Position}: row 0 is the top row and
 * column 0 is the leftmost column.
 *
 * @see Tile
 * @see BoardGenerator
 */
public class Board {

    private final int rows;
    private final int cols;
    private final Tile[][] tiles;

    /**
     * Creates a board without stones.
     *
     * @param rows the number of rows, positive
     * @param cols the number of columns, positive
     * @throws IllegalArgumentException if a size is not positive
     */
    public Board(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Invalid board size: " + rows + "x" + cols);
        }
        this.rows = rows;
        this.cols = cols;
        this.tiles = new Tile[rows][cols];
        for (Tile[] row : tiles) {
            java.util.Arrays.fill(row, Tile.EMPTY);
        }
    }

    /**
     * Creates a board from text, one string per row. Use {@code '#'} for a
     * stone and {@code '.'} for an empty cell. For example:
     * <pre>{@code
     * Board board = Board.parse(List.of(
     *         "....",
     *         ".#..",
     *         "...."));
     * }</pre>
     *
     * @param lines the rows of the board, at least one, all of the same
     * non-zero length
     * @return the board described by the text
     * @throws IllegalArgumentException if the text is empty, the rows have
     * different lengths or a character is unknown
     */
    public static Board parse(List<String> lines) {
        if (lines.isEmpty() || lines.get(0).isEmpty()) {
            throw new IllegalArgumentException("The board text is empty");
        }
        int width = lines.get(0).length();
        Board board = new Board(lines.size(), width);
        for (int r = 0; r < lines.size(); r++) {
            if (lines.get(r).length() != width) {
                throw new IllegalArgumentException("Row " + r + " has a different length");
            }
            for (int c = 0; c < width; c++) {
                board.tiles[r][c] = Tile.fromSymbol(lines.get(r).charAt(c));
            }
        }
        return board;
    }

    /**
     * Returns the number of rows.
     *
     * @return the height of the board in cells
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return the width of the board in cells
     */
    public int getCols() {
        return cols;
    }

    /**
     * Tells whether a position is on the board.
     *
     * @param position the position to check
     * @return {@code true} if both its row and column are within the board
     */
    public boolean isInside(Position position) {
        return position.row() >= 0 && position.row() < rows
                && position.col() >= 0 && position.col() < cols;
    }

    /**
     * Returns the tile at a position.
     *
     * @param position a position on the board
     * @return the tile there
     * @throws IllegalArgumentException if the position is outside the board
     */
    public Tile getTile(Position position) {
        if (!isInside(position)) {
            throw new IllegalArgumentException("Outside the board: " + position);
        }
        return tiles[position.row()][position.col()];
    }

    /**
     * Tells whether the snake can enter a cell: it must be on the board and
     * not a stone.
     *
     * @param position the position to check; it may be outside the board
     * @return {@code true} if the position is on the board and empty
     */
    public boolean isFree(Position position) {
        return isInside(position) && tiles[position.row()][position.col()] == Tile.EMPTY;
    }

    /**
     * Returns the middle cell of the board, where the snake starts. On a
     * board with an even size this is the cell just after the exact middle.
     *
     * @return the position {@code (rows / 2, cols / 2)}
     */
    public Position center() {
        return new Position(rows / 2, cols / 2);
    }

    /**
     * Counts the cells that are not stones.
     *
     * @return the number of empty cells
     */
    public int countFree() {
        int count = 0;
        for (Tile[] row : tiles) {
            for (Tile tile : row) {
                if (tile == Tile.EMPTY) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Checks that the board has no closed-off areas. It runs a breadth-first
     * search from the first empty cell and compares the number of reached
     * cells with the number of all empty cells.
     * <p>
     * This is what makes a generated board playable: if the empty cells are
     * connected, the snake can get to every one of them, and the food can
     * never appear in an unreachable pocket.
     *
     * @return {@code true} if every empty cell can be reached from every
     * other one through empty cells; also {@code true} if there is no empty
     * cell at all
     */
    public boolean isConnected() {
        Position start = firstFree();
        if (start == null) {
            return true;
        }
        boolean[][] seen = new boolean[rows][cols];
        Deque<Position> queue = new ArrayDeque<>();
        queue.add(start);
        seen[start.row()][start.col()] = true;
        int reached = 0;
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            reached++;
            for (Direction direction : Direction.values()) {
                Position next = current.step(direction);
                if (isFree(next) && !seen[next.row()][next.col()]) {
                    seen[next.row()][next.col()] = true;
                    queue.add(next);
                }
            }
        }
        return reached == countFree();
    }

    /**
     * Changes one cell. It is package-private on purpose: only the
     * {@link BoardGenerator} builds boards, the game and the view cannot
     * modify them.
     *
     * @param position a position on the board
     * @param tile the new tile
     */
    void setTile(Position position, Tile tile) {
        tiles[position.row()][position.col()] = tile;
    }

    /**
     * Finds the first empty cell, searching row by row.
     *
     * @return the position of the first empty cell, or {@code null} if the
     * board consists of stones only
     */
    private Position firstFree() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (tiles[r][c] == Tile.EMPTY) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

}