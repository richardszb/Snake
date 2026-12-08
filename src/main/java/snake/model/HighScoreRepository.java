package snake.model;

import java.util.List;

/**
 * The storage of the leaderboard: what the {@link Leaderboard} expects from
 * a storage.
 * <p>
 * It is an interface because the leaderboard does not care <em>how</em> the
 * results are stored. The program uses a database (SQLite or MySQL, in the
 * class {@code JdbcHighScoreRepository}), while the tests use a plain list
 * in memory, so the rules of the leaderboard can be tested without a
 * database.
 * <p>
 * The methods work with the model ({@link HighScore}); the caller sees no
 * SQL, connection or table. The DTO for the view is not made here but in
 * the {@link Leaderboard}.
 *
 * @see Leaderboard
 * @see StorageException
 */
public interface HighScoreRepository {

    /**
     * Stores one result.
     *
     * @param highScore the result to store
     * @throws StorageException if the result could not be stored
     */
    void save(HighScore highScore) throws StorageException;

    /**
     * Returns the best results: sorted by score in descending order, and if
     * the scores are equal, the earlier result comes first.
     *
     * @param limit the maximum number of results to return
     * @return the results, the best first; empty if there is no result yet
     * @throws StorageException if the results could not be read
     */
    List<HighScore> findTop(int limit) throws StorageException;

    /**
     * Deletes all results.
     *
     * @throws StorageException if the results could not be deleted
     */
    void deleteAll() throws StorageException;

}