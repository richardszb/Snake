package snake.model;

/**
 * The kind of a cell on the board.
 * <p>
 * In a board text (see {@link Board#parse(java.util.List)}) one character
 * stands for one cell. The snake and the food are not tiles: they are
 * stored by the game and drawn on top of the empty cells.
 *
 * @see Board
 */
public enum Tile {
    /** A stone: nothing can enter it, the snake dies if it hits one. */
    STONE('#'),
    /** An empty desert cell: the snake can move on it. */
    EMPTY('.');

    private final char symbol;

    /**
     * Creates a tile with the given character.
     *
     * @param symbol the character that stands for this tile in a board text
     */
    Tile(char symbol) {
        this.symbol = symbol;
    }

    /**
     * Returns the character of this tile in a board text.
     *
     * @return {@code '#'} for a stone, {@code '.'} for an empty cell
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Finds the tile that belongs to a character of a board text.
     *
     * @param symbol the character, for example {@code '#'}
     * @return the tile with that symbol
     * @throws IllegalArgumentException if no tile has that symbol
     */
    public static Tile fromSymbol(char symbol) {
        for (Tile tile : values()) {
            if (tile.symbol == symbol) {
                return tile;
            }
        }
        throw new IllegalArgumentException("Unknown tile symbol: '" + symbol + "'");
    }

}