package snake.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The backend of the leaderboard: the view calls this class and only this
 * class. It knows the rules of the leaderboard (which names are accepted,
 * when a result is created, what the rank is), leaves the storage to a
 * {@link HighScoreRepository} and gives {@link HighScoreDto} objects to the
 * view.
 * <p>
 * This is the border between the model and the DTO:
 * <ul>
 * <li>Inwards (towards the storage) goes the model: the view gives plain
 * values (name, score), and the leaderboard builds a {@link HighScore} from
 * them with the current time.</li>
 * <li>Outwards (towards the view) goes the DTO: the storage returns
 * {@link HighScore} objects and the leaderboard turns them into DTOs with
 * the rank.</li>
 * </ul>
 * This way the view sees no SQL, no connection and no model class.
 *
 * @see HighScoreRepository
 */
public class Leaderboard {

    /** The maximum length of a name; it equals the VARCHAR(50) of the table. */
    public static final int MAX_NAME_LENGTH = 50;

    private final HighScoreRepository repository;

    /**
     * Creates a leaderboard on top of a storage.
     *
     * @param repository the storage (in the program a database, in the tests
     * a list in memory)
     */
    public Leaderboard(HighScoreRepository repository) {
        this.repository = repository;
    }

    /**
     * Saves a result with the current time. The leading and trailing spaces
     * of the name are removed.
     *
     * @param name the name of the player; 1 to {@link #MAX_NAME_LENGTH}
     * characters without the surrounding spaces
     * @param score the score
     * @throws IllegalArgumentException if the name is empty or too long
     * @throws StorageException if the result could not be stored
     */
    public void save(String name, int score) throws StorageException {
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Invalid name: '" + name + "'");
        }
        repository.save(new HighScore(name.strip(), score, LocalDateTime.now()));
    }

    /**
     * Returns the best results for the view: DTOs with a rank, the best one
     * first.
     *
     * @param limit the maximum number of results, positive
     * @return the results; empty if there is no result yet
     * @throws IllegalArgumentException if the limit is not positive
     * @throws StorageException if the results could not be read
     */
    public List<HighScoreDto> top(int limit) throws StorageException {
        if (limit <= 0) {
            throw new IllegalArgumentException("The limit must be positive: " + limit);
        }
        List<HighScore> best = repository.findTop(limit);
        List<HighScoreDto> result = new ArrayList<>();
        for (int i = 0; i < best.size(); i++) {
            result.add(toDto(i + 1, best.get(i)));
        }
        return result;
    }

    /**
     * Deletes all results.
     *
     * @throws StorageException if the results could not be deleted
     */
    public void clear() throws StorageException {
        repository.deleteAll();
    }

    /**
     * Turns a model into a DTO: it copies the fields and adds the rank.
     *
     * @param rank the rank, starting at 1
     * @param highScore the result
     * @return the DTO for the view
     */
    static HighScoreDto toDto(int rank, HighScore highScore) {
        return new HighScoreDto(rank, highScore.name(), highScore.score(), highScore.createdAt());
    }

    /**
     * Tells whether a name is accepted: 1 to {@link #MAX_NAME_LENGTH}
     * characters without the surrounding spaces. The view uses it too before
     * saving, so the player gets a friendly message instead of an exception.
     * <p>
     * This is plain input validation, not the protection against SQL
     * injection (that is the job of the {@code PreparedStatement} in the
     * storage).
     *
     * @param name the name to check, may be {@code null}
     * @return {@code true} if the name is accepted
     */
    public static boolean isValidName(String name) {
        return name != null && !name.isBlank() && name.strip().length() <= MAX_NAME_LENGTH;
    }

}