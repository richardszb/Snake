package snake.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import snake.model.HighScore;
import snake.model.StorageException;

/**
 * Tests of the {@link JdbcHighScoreRepository} class. Every test gets an
 * <em>empty, temporary</em> SQLite file and deletes it at the end, so the
 * tests do not touch the real {@code snake.db} and do not depend on each
 * other. This is why the repository has a second constructor with a URL.
 * <p>
 * The first test also checks the code-first behavior: the temporary file has
 * no table, so the repository has to create it.
 */
public class JdbcHighScoreRepositoryTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 8, 10, 15, 30);

    private Path file;
    private JdbcHighScoreRepository repository;

    /** Creates an empty temporary database file before each test. */
    @Before
    public void createEmptyDatabase() throws IOException {
        file = Files.createTempFile("snake-test", ".db");
        repository = new JdbcHighScoreRepository("jdbc:sqlite:" + file, null, null);
    }

    /** Deletes the temporary file after each test. */
    @After
    public void deleteDatabase() throws IOException {
        Files.deleteIfExists(file);
    }

    /** An empty database (no table yet) gives an empty list: the table is created on demand. */
    @Test
    public void emptyDatabaseGivesEmptyList() throws StorageException {
        assertTrue(repository.findTop(10).isEmpty());
    }

    /** A saved result is read back with the same values. */
    @Test
    public void savedScoreIsReadBack() throws StorageException {
        repository.save(new HighScore("Anna", 42, T0));

        List<HighScore> top = repository.findTop(10);
        assertEquals(1, top.size());
        assertEquals(new HighScore("Anna", 42, T0), top.get(0));
    }

    /** The best score comes first. */
    @Test
    public void topIsOrderedByScoreDescending() throws StorageException {
        repository.save(new HighScore("Bence", 10, T0));
        repository.save(new HighScore("Csilla", 30, T0.plusMinutes(1)));
        repository.save(new HighScore("David", 20, T0.plusMinutes(2)));

        List<HighScore> top = repository.findTop(10);

        assertEquals("Csilla", top.get(0).name());
        assertEquals("David", top.get(1).name());
        assertEquals("Bence", top.get(2).name());
    }

    /** With equal scores the earlier result comes first. */
    @Test
    public void equalScoresAreOrderedByDateAscending() throws StorageException {
        repository.save(new HighScore("Later", 10, T0.plusHours(1)));
        repository.save(new HighScore("Earlier", 10, T0));

        List<HighScore> top = repository.findTop(10);

        assertEquals("Earlier", top.get(0).name());
        assertEquals("Later", top.get(1).name());
    }

    /** The limit cuts the list: with 15 results the top 10 are the best ones. */
    @Test
    public void limitCutsTheList() throws StorageException {
        for (int i = 1; i <= 15; i++) {
            repository.save(new HighScore("Player " + i, i, T0.plusSeconds(i)));
        }

        List<HighScore> top = repository.findTop(10);

        assertEquals(10, top.size());
        assertEquals(15, top.get(0).score());
        assertEquals(6, top.get(9).score());
    }

    /**
     * A name that looks like an SQL attack is stored as plain text. If the
     * name were concatenated into the SQL, it would run a second statement;
     * thanks to the PreparedStatement it is just a strange text.
     */
    @Test
    public void nameWithSqlInItIsStoredAsPlainText() throws StorageException {
        String evil = "Robert'); DROP TABLE highscores; --";

        repository.save(new HighScore(evil, 5, T0));

        List<HighScore> top = repository.findTop(10);
        assertEquals(1, top.size());
        assertEquals(evil, top.get(0).name());
    }

    /** Deleting all results empties the table. */
    @Test
    public void deleteAllEmptiesTheTable() throws StorageException {
        repository.save(new HighScore("Ferenc", 1, T0));
        repository.save(new HighScore("Greta", 2, T0));

        repository.deleteAll();

        assertTrue(repository.findTop(10).isEmpty());
    }

    /** The data is in the file, so another repository on the same file sees it. */
    @Test
    public void anotherRepositoryOnTheSameFileSeesTheData() throws StorageException {
        repository.save(new HighScore("Hanna", 7, T0));

        JdbcHighScoreRepository another
                = new JdbcHighScoreRepository("jdbc:sqlite:" + file, null, null);

        assertEquals(1, another.findTop(10).size());
    }

    /** If the database cannot be reached, the SQLException comes as a StorageException. */
    @Test(expected = StorageException.class)
    public void unreachableDatabaseGivesStorageException() throws StorageException {
        new JdbcHighScoreRepository(
                "jdbc:mysql://localhost:1/nothing?connectTimeout=500", "x", "x").findTop(1);
    }

}