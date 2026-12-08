package snake;

import static org.junit.Assert.assertNotNull;

import org.junit.Test;

/**
 * Simple test of the {@link Snake} entry point: the main method opens a
 * window, so only the wiring of the layers is tested.
 */
public class SnakeTest {

    /** The leaderboard can be created without a database connection. */
    @Test
    public void leaderboardIsCreated() {
        assertNotNull(Snake.createLeaderboard());
    }

}