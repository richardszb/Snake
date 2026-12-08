package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.time.LocalDateTime;
import org.junit.Test;

/**
 * Simple tests of the {@link HighScore} record: the accessors and the
 * equality.
 */
public class HighScoreTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 8, 20, 0, 0);

    /** The accessors return the values given to the constructor. */
    @Test
    public void accessorsReturnTheGivenValues() {
        HighScore score = new HighScore("Anna", 12, TIME);
        assertEquals("Anna", score.name());
        assertEquals(12, score.score());
        assertEquals(TIME, score.createdAt());
    }

    /** Two results with the same values are equal, with different values they are not. */
    @Test
    public void equalityIsByValue() {
        assertEquals(new HighScore("Anna", 12, TIME), new HighScore("Anna", 12, TIME));
        assertNotEquals(new HighScore("Anna", 12, TIME), new HighScore("Anna", 13, TIME));
    }

}