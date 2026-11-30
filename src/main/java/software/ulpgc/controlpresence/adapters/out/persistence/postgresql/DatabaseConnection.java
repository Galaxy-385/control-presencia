
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides connections to the PostgreSQL database.
 */
public class DatabaseConnection {

    private static final String URL_VARIABLE = "DATABASE_URL";
    private static final String USER_VARIABLE = "DATABASE_USER";
    private static final String PASSWORD_VARIABLE = "DATABASE_PASSWORD";

    /**
     * Opens a connection to the PostgreSQL database.
     *
     * @return an active database connection
     * @throws SQLException if the connection cannot be established
     */
    public Connection connect() throws SQLException {
        String url = System.getenv(URL_VARIABLE);
        String user = System.getenv(USER_VARIABLE);
        String password = System.getenv(PASSWORD_VARIABLE);

        if (url == null || url.isBlank()
                || user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Database environment variables are not configured."
            );
        }

        return DriverManager.getConnection(url, user, password);
    }
}
