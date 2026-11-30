
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * PostgreSQL implementation of the person repository.
 */
public class PostgreSqlPersonRepository implements PersonRepository {

    private static final String FIND_BY_ID_QUERY = """
            SELECT id, employee_number, full_name
            FROM people
            WHERE id = ?
            """;

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the repository using the database connection provider.
     *
     * @param databaseConnection the database connection provider
     */
    public PostgreSqlPersonRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = Objects.requireNonNull(
                databaseConnection,
                "Database connection cannot be null"
        );
    }

    /**
     * Finds a person by their unique identifier.
     *
     * @param id the person's identifier
     * @return an optional containing the person if found
     */
    @Override
    public Optional<Person> findById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_QUERY)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                Person person = new Person(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("employee_number"),
                        resultSet.getString("full_name")
                );

                return Optional.of(person);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve person from the database.",
                    exception
            );
        }
    }
}
