package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.Test;

/**
 * Tests of the {@link Leaderboard} class without a database: the storage is
 * a list in memory. This is the use of the {@link HighScoreRepository}
 * interface: the rules of the leaderboard (name check, creation time,
 * model to DTO conversion, rank, size of the list) are tested quickly,
 * without files or a server. The SQL is tested separately in the tests of
 * the JDBC repository.
 */
public class LeaderboardTest {

    /** A storage in a list, used instead of the JDBC storage in the tests. */
    private static class InMemoryRepository implements HighScoreRepository {

        private final List<HighScore> scores = new ArrayList<>();

        @Override
        public void save(HighScore highScore) {
            scores.add(highScore);
        }

        @Override
        public List<HighScore> findTop(int limit) {
            return scores.stream()
                    .sorted(Comparator.comparingInt(HighScore::score).reversed()
                            .thenComparing(HighScore::createdAt))
                    .limit(limit)
                    .toList();
        }

        @Override
        public void deleteAll() {
            scores.clear();
        }
    }

    private final InMemoryRepository repository = new InMemoryRepository();
    private final Leaderboard leaderboard = new Leaderboard(repository);

    /** Saving stores the model with the trimmed name and the current time. */
    @Test
    public void saveBuildsTheModelWithTheTrimmedNameAndTheCurrentTime() throws StorageException {
        LocalDateTime before = LocalDateTime.now().withNano(0);

        leaderboard.save("  Anna  ", 42);

        assertEquals(1, repository.scores.size());
        HighScore saved = repository.scores.get(0);
        assertEquals("Anna", saved.name());
        assertEquals(42, saved.score());
        assertFalse(saved.createdAt().isBefore(before));
    }

    /** The top list gives DTOs with ranks, the best first, and respects the limit. */
    @Test
    public void topGivesDtosWithRanksBestFirst() throws StorageException {
        leaderboard.save("Bence", 10);
        leaderboard.save("Csilla", 30);
        leaderboard.save("David", 20);

        List<HighScoreDto> top = leaderboard.top(2);

        assertEquals(2, top.size());
        assertEquals(1, top.get(0).rank());
        assertEquals("Csilla", top.get(0).name());
        assertEquals(30, top.get(0).score());
        assertEquals(2, top.get(1).rank());
        assertEquals("David", top.get(1).name());
    }

    /** The conversion copies the model and adds the rank. */
    @Test
    public void toDtoCopiesTheModelAndAddsTheRank() {
        LocalDateTime t = LocalDateTime.of(2026, 11, 20, 10, 15, 30);

        HighScoreDto dto = Leaderboard.toDto(3, new HighScore("Emma", 7, t));

        assertEquals(new HighScoreDto(3, "Emma", 7, t), dto);
    }

    /** Without results the top list is empty. */
    @Test
    public void emptyLeaderboardGivesEmptyList() throws StorageException {
        assertTrue(leaderboard.top(10).isEmpty());
    }

    /** A blank name is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void emptyNameIsRejected() throws StorageException {
        leaderboard.save("   ", 1);
    }

    /** A {@code null} name is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void nullNameIsRejected() throws StorageException {
        leaderboard.save(null, 1);
    }

    /** A name longer than the limit is rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void tooLongNameIsRejected() throws StorageException {
        leaderboard.save("x".repeat(Leaderboard.MAX_NAME_LENGTH + 1), 1);
    }

    /** The limit of the top list must be positive. */
    @Test(expected = IllegalArgumentException.class)
    public void limitMustBePositive() throws StorageException {
        leaderboard.top(0);
    }

    /** Clearing deletes every result. */
    @Test
    public void clearEmptiesTheLeaderboard() throws StorageException {
        leaderboard.save("Anna", 1);
        leaderboard.save("Bence", 2);

        leaderboard.clear();

        assertTrue(leaderboard.top(10).isEmpty());
    }

    /** A rejected name does not reach the storage. */
    @Test
    public void rejectedNamesAreNotStored() {
        try {
            leaderboard.save("", 1);
        } catch (IllegalArgumentException | StorageException e) {
            // expected
        }

        assertTrue(repository.scores.isEmpty());
    }

    /** Name check: not null, not blank and at most the maximum length. */
    @Test
    public void isValidNameChecksBlankAndLength() {
        assertTrue(Leaderboard.isValidName("Anna"));
        assertTrue(Leaderboard.isValidName(" Anna "));
        assertTrue(Leaderboard.isValidName("x".repeat(Leaderboard.MAX_NAME_LENGTH)));
        assertFalse(Leaderboard.isValidName(null));
        assertFalse(Leaderboard.isValidName(""));
        assertFalse(Leaderboard.isValidName("   "));
        assertFalse(Leaderboard.isValidName("x".repeat(Leaderboard.MAX_NAME_LENGTH + 1)));
    }

    /** A rank is assigned after sorting; equal scores keep the earlier result first. */
    @Test
    public void equalScoresKeepTheEarlierResultFirst() throws StorageException {
        repository.save(new HighScore("Late", 5, LocalDateTime.of(2026, 1, 2, 0, 0)));
        repository.save(new HighScore("Early", 5, LocalDateTime.of(2026, 1, 1, 0, 0)));

        List<HighScoreDto> top = leaderboard.top(10);

        assertEquals("Early", top.get(0).name());
        assertEquals("Late", top.get(1).name());
    }

}