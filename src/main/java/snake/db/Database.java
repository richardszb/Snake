package snake.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * The connection settings of the database in one place. This is the only
 * file to edit when the program should use the MySQL server instead of
 * SQLite: the rest of the program ({@link JdbcHighScoreRepository}, the
 * leaderboard, the view) works the same with both.
 * <p>
 * A JDBC URL is a text that tells JDBC <em>which</em> driver to use for
 * <em>which</em> database:
 * <pre>
 * jdbc:sqlite:snake.db                      the SQLite driver, the file snake.db
 * jdbc:mysql://localhost:3306/progtech      the MySQL driver, the database
 *                                           "progtech" of the server on port 3306
 * </pre>
 * The driver does not have to be loaded by hand: the jar files listed in the
 * {@code pom.xml} are found on the classpath, and JDBC picks one by the
 * beginning of the URL.
 */
public final class Database {

    // ----- SQLite (default) -----
    // The database is a single file in the folder the program is started
    // from. It needs no server, user or password. If the file does not
    // exist, the driver creates it.

    /** The JDBC URL of the database. */
    public static final String URL = "jdbc:sqlite:snake.db";
    /** The user name, {@code null} for SQLite. */
    public static final String USER = null;
    /** The password, {@code null} for SQLite. */
    public static final String PASSWORD = null;

    // ----- MySQL (Docker) -----
    // To use the MySQL container, comment out the three lines above and
    // use these three instead. The user, the password and the database name
    // are the MYSQL_USER / MYSQL_PASSWORD / MYSQL_DATABASE values the
    // container was started with.
    // public static final String URL = "jdbc:mysql://localhost:3306/progtech";
    // public static final String USER = "progtech";
    // public static final String PASSWORD = "progtech";

    /**
     * The class has only static members.
     */
    private Database() {
    }

    /**
     * Opens a new connection to the database. The caller has to close it, so
     * always use it in a try-with-resources statement (see
     * {@link JdbcHighScoreRepository}).
     *
     * @return the opened connection
     * @throws SQLException if the connection fails (the server is not
     * running, the password is wrong, there is no such database, and so on)
     */
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}