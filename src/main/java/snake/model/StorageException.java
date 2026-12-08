package snake.model;

/**
 * Signals that the high scores could not be stored or read, for example
 * because the database is not reachable.
 * <p>
 * The repository implementation ({@code JdbcHighScoreRepository}) wraps the
 * {@link java.sql.SQLException} into this exception. This way the model and
 * the view do not depend on {@code java.sql}: they do not care whether the
 * failure came from an SQL server or from a file.
 * <p>
 * It is a checked exception, so the caller has to decide what to do with it
 * (the game shows a message and carries on).
 *
 * @see HighScoreRepository
 */
public class StorageException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what went wrong, in plain words
     * @param cause the original exception, for example an SQLException
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

}