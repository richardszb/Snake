package snake.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.time.LocalDateTime;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import org.junit.Test;
import snake.model.HighScoreDto;

/**
 * Tests of the {@link HighScoresDialog} class. The window itself needs a
 * screen, so the tests check the table content, which is built by a static
 * method and needs no window.
 */
public class HighScoresDialogTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 8, 20, 5, 0);

    /** Every result becomes one row with the rank, the name, the score and the formatted date. */
    @Test
    public void everyResultIsARow() {
        DefaultTableModel model = HighScoresDialog.createTableModel(List.of(
                new HighScoreDto(1, "Anna", 12, TIME),
                new HighScoreDto(2, "Bence", 7, TIME)));

        assertEquals(2, model.getRowCount());
        assertEquals(1, model.getValueAt(0, 0));
        assertEquals("Anna", model.getValueAt(0, 1));
        assertEquals(12, model.getValueAt(0, 2));
        assertEquals("2026-12-08 20:05", model.getValueAt(0, 3));
        assertEquals("Bence", model.getValueAt(1, 1));
    }

    /** Without results the table is empty but has its columns. */
    @Test
    public void noResultsGiveNoRows() {
        DefaultTableModel model = HighScoresDialog.createTableModel(List.of());
        assertEquals(0, model.getRowCount());
        assertEquals(HighScoresDialog.COLUMNS.length, model.getColumnCount());
    }

    /** The cells cannot be edited. */
    @Test
    public void cellsAreNotEditable() {
        DefaultTableModel model = HighScoresDialog.createTableModel(List.of(
                new HighScoreDto(1, "Anna", 12, TIME)));
        assertFalse(model.isCellEditable(0, 1));
    }

}