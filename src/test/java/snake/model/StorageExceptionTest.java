package snake.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

/**
 * Simple tests of the {@link StorageException} class: it keeps the message
 * and the original cause.
 */
public class StorageExceptionTest {

    /** The message and the cause are available after the exception is created. */
    @Test
    public void keepsMessageAndCause() {
        Exception cause = new IllegalStateException("db down");
        StorageException exception = new StorageException("Could not save", cause);
        assertEquals("Could not save", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

}