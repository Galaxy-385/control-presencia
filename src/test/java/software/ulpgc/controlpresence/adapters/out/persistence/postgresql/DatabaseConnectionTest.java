
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql;

import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the PostgreSQL database connection.
 */
class DatabaseConnectionTest {

    @Test
    void shouldEstablishDatabaseConnection() throws Exception {
        DatabaseConnection databaseConnection = new DatabaseConnection();

        try (Connection connection = databaseConnection.connect()) {
            assertNotNull(connection);
            assertTrue(connection.isValid(5));
        }
    }
}
