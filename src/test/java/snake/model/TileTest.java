package snake.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests of the {@link Tile} enum: the symbols used in board texts.
 */
public class TileTest {

    /** Each known character gives the matching tile. */
    @Test
    public void fromSymbolFindsEachTile() {
        assertEquals(Tile.STONE, Tile.fromSymbol('#'));
        assertEquals(Tile.EMPTY, Tile.fromSymbol('.'));
    }

    /** Converting a tile to its symbol and back gives the same tile. */
    @Test
    public void symbolsRoundTrip() {
        for (Tile tile : Tile.values()) {
            assertEquals(tile, Tile.fromSymbol(tile.getSymbol()));
        }
    }

    /** An unknown character is rejected with an exception. */
    @Test(expected = IllegalArgumentException.class)
    public void unknownSymbolIsRejected() {
        Tile.fromSymbol('x');
    }

}