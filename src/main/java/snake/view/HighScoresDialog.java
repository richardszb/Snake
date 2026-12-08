package snake.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import snake.model.HighScoreDto;

/**
 * The window of the leaderboard: a table ({@link JTable}) with the best
 * results. The data arrives ready-made (the {@link SnakeGUI} asks the
 * backend for it and gets DTOs), so this class knows nothing about the
 * database.
 *
 * @see HighScoreDto
 */
@SuppressWarnings("serial") // JDialog is Serializable, but the window is never saved
public final class HighScoresDialog extends JDialog {

    private static final DateTimeFormatter DATE_FORMAT
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** The titles of the table columns. */
    static final String[] COLUMNS = {"#", "Name", "Score", "Date"};

    /**
     * Creates the window. It is modal: the game window cannot be used until
     * it is closed.
     *
     * @param owner the main window; the dialog appears in the middle of it
     * @param highScores the results, the best first
     */
    public HighScoresDialog(Frame owner, List<HighScoreDto> highScores) {
        super(owner, "High scores", true);

        JTable table = new JTable(createTableModel(highScores));
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.setPreferredScrollableViewportSize(new Dimension(400, 180));

        if (highScores.isEmpty()) {
            add(new JLabel("No high scores yet. Be the first!", JLabel.CENTER), BorderLayout.NORTH);
        }
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton ok = new JButton("OK");
        ok.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(ok);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);

        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Builds the table content from the results. The cells cannot be edited:
     * the table only displays.
     *
     * @param highScores the results, the best first
     * @return a table model with one row per result
     */
    static DefaultTableModel createTableModel(List<HighScoreDto> highScores) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (HighScoreDto highScore : highScores) {
            model.addRow(new Object[]{
                highScore.rank(),
                highScore.name(),
                highScore.score(),
                highScore.createdAt().format(DATE_FORMAT)
            });
        }
        return model;
    }

}