package snake.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import snake.model.HighScore;
import snake.model.HighScoreRepository;
import snake.model.StorageException;

/**
 * The storage of the leaderboard in a database, using JDBC. This is the
 * <em>only</em> class that contains SQL and talks to the database. To the
 * outside it is a {@link HighScoreRepository}: it receives and returns the
 * model ({@link HighScore}) and reports every failure as a
 * {@link StorageException}.
 * <p>
 * <b>Code first:</b> the table is created by the program if it does not
 * exist yet ({@code CREATE TABLE IF NOT EXISTS}), so an empty SQLite file or
 * a freshly started MySQL container works at once.
 * <p>
 * Every operation opens and closes its <b>own connection</b>
 * (try-with-resources). For a desktop game this is more than enough, and
 * there is no connection left open by mistake or dropped by the server.
 * <p>
 * Every statement is a {@link PreparedStatement}: the values coming from the
 * user (name, score) are bound to the {@code ?} placeholders. This protects
 * against SQL injection, since a name stays plain text even if it contains an
 * apostrophe or an SQL keyword.
 *
 * @see Database
 */
public class JdbcHighScoreRepository implements HighScoreRepository {

    // The same SQL works in SQLite and in MySQL.
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS highscores (
                name       VARCHAR(50) NOT NULL,
                score      INTEGER     NOT NULL,
                created_at TIMESTAMP   NOT NULL
            )""";
    private static final String INSERT
            = "INSERT INTO highscores (name, score, created_at) VALUES (?, ?, ?)";
    private static final String SELECT_TOP = """
            SELECT name, score, created_at
            FROM highscores
            ORDER BY score DESC, created_at ASC
            LIMIT ?""";
    private static final String DELETE_ALL = "DELETE FROM highscores";

    private final String url;
    private final String user;
    private final String password;
    private boolean tableChecked;

    /**
     * Creates a repository that uses the database configured in
     * {@link Database}.
     */
    public JdbcHighScoreRepository() {
        this(Database.URL, Database.USER, Database.PASSWORD);
    }

    /**
     * Creates a repository that uses any database. The tests give a
     * temporary SQLite file, so they do not write to the real leaderboard.
     *
     * @param url the JDBC URL
     * @param user the user name, {@code null} for SQLite
     * @param password the password, {@code null} for SQLite
     */
    public JdbcHighScoreRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(HighScore highScore) throws StorageException {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, highScore.name());
            statement.setInt(2, highScore.score());
            statement.setTimestamp(3, Timestamp.valueOf(highScore.createdAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Could not save the score: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<HighScore> findTop(int limit) throws StorageException {
        List<HighScore> result = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_TOP)) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new HighScore(
                            rows.getString("name"),
                            rows.getInt("score"),
                            rows.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Could not read the leaderboard: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteAll() throws StorageException {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE_ALL);
        } catch (SQLException e) {
            throw new StorageException("Could not clear the leaderboard: " + e.getMessage(), e);
        }
    }

    /**
     * Opens a new connection and, the first time, creates the table if it
     * does not exist yet.
     *
     * @return the opened connection; the caller closes it
     * @throws SQLException if the connection or the table creation fails
     */
    private Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url, user, password);
        if (!tableChecked) {
            try (Statement statement = connection.createStatement()) {
                statement.execute(CREATE_TABLE);
                tableChecked = true;
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
        }
        return connection;
    }

}