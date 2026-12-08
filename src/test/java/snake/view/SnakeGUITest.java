package snake.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Simple tests of the {@link SnakeGUI} class. The window needs a screen, so
 * only the time formatting is tested here; the rules of the game are tested
 * in the model.
 */
public class SnakeGUITest {

    /** Times are shown as minutes and two-digit seconds. */
    @Test
    public void formatTimeShowsMinutesAndSeconds() {
        assertEquals("0:00", SnakeGUI.formatTime(0));
        assertEquals("0:59", SnakeGUI.formatTime(59_999));
        assertEquals("1:01", SnakeGUI.formatTime(61_000));
        assertEquals("60:00", SnakeGUI.formatTime(3_600_000));
    }

}