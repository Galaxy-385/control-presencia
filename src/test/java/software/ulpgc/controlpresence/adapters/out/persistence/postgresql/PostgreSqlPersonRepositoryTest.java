
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the PostgreSQL implementation of the person repository.
 */
class PostgreSqlPersonRepositoryTest {

    private final DatabaseConnection databaseConnection =
            new DatabaseConnection();

    private final PostgreSqlPersonRepository repository =
            new PostgreSqlPersonRepository(databaseConnection);

    @Test
    void shouldFindPersonById() throws Exception {
        UUID id = UUID.randomUUID();
        String employeeNumber = "TEST-" + UUID.randomUUID();
        Person expectedPerson = new Person(
                id,
                employeeNumber,
                "Test Person"
        );

        String insertQuery = """
                INSERT INTO people (id, employee_number, full_name)
                VALUES (?, ?, ?)
                """;

        String deleteQuery = """
                DELETE FROM people WHERE id = ?
                """;

        try {
            try (Connection connection = databaseConnection.connect();
                 PreparedStatement statement =
                         connection.prepareStatement(insertQuery)) {

                statement.setObject(1, id);
                statement.setString(2, employeeNumber);
                statement.setString(3, expectedPerson.fullName());

                statement.executeUpdate();
            }

            Optional<Person> result = repository.findById(id);

            assertEquals(Optional.of(expectedPerson), result);

        } finally {
            try (Connection connection = databaseConnection.connect();
                 PreparedStatement statement =
                         connection.prepareStatement(deleteQuery)) {

                statement.setObject(1, id);
                statement.executeUpdate();
            }
        }
    }
}
