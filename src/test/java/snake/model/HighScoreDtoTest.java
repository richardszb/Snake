package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.time.LocalDateTime;
import org.junit.Test;

/**
 * Simple tests of the {@link HighScoreDto} record: the accessors and the
 * equality.
 */
public class HighScoreDtoTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 8, 20, 0, 0);

    /** The accessors return the values given to the constructor. */
    @Test
    public void accessorsReturnTheGivenValues() {
        HighScoreDto dto = new HighScoreDto(1, "Anna", 12, TIME);
        assertEquals(1, dto.rank());
        assertEquals("Anna", dto.name());
        assertEquals(12, dto.score());
        assertEquals(TIME, dto.createdAt());
    }

    /** Two DTOs with the same values are equal, with a different rank they are not. */
    @Test
    public void equalityIsByValue() {
        assertEquals(new HighScoreDto(1, "Anna", 12, TIME), new HighScoreDto(1, "Anna", 12, TIME));
        assertNotEquals(new HighScoreDto(1, "Anna", 12, TIME), new HighScoreDto(2, "Anna", 12, TIME));
    }

}