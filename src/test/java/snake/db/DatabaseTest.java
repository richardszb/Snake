package snake.db;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Simple tests of the {@link Database} class: the configuration is filled in
 * and the URL is a JDBC URL. It does not open a connection, so it does not
 * create the real {@code snake.db} file.
 */
public class DatabaseTest {

    /** The URL is set and starts with the JDBC prefix. */
    @Test
    public void urlIsAJdbcUrl() {
        assertNotNull(Database.URL);
        assertTrue(Database.URL.startsWith("jdbc:"));
    }

}