package snake;

import javax.swing.SwingUtilities;
import snake.db.JdbcHighScoreRepository;
import snake.model.Leaderboard;
import snake.view.SnakeGUI;

/**
 * The entry point of the program. The layers are connected here: the view
 * gets the backend ({@link Leaderboard}), and the backend gets the JDBC
 * storage. The view does not know how the results are stored; to use another
 * storage, only {@link #createLeaderboard()} changes.
 */
public class Snake {

    /**
     * Creates the backend of the leaderboard on top of the database storage.
     * It does not open a connection yet.
     *
     * @return the leaderboard
     */
    static Leaderboard createLeaderboard() {
        return new Leaderboard(new JdbcHighScoreRepository());
    }

    /**
     * Starts the game.
     *
     * @param args the command line arguments (not used)
     */
    public static void main(String[] args) {
        Leaderboard leaderboard = createLeaderboard();
        // The window is built on the event dispatch thread (EDT).
        SwingUtilities.invokeLater(() -> new SnakeGUI(leaderboard));
    }

}