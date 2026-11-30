
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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

    private static final String FIND_ALL_QUERY = """
            SELECT id, employee_number, full_name
            FROM people
            ORDER BY full_name, employee_number
            """;

    private static final String SAVE_QUERY = """
            INSERT INTO people (id, employee_number, full_name)
            VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                employee_number = EXCLUDED.employee_number,
                full_name = EXCLUDED.full_name
            """;

    private static final String DELETE_QUERY = """
            DELETE FROM people
            WHERE id = ?
            """;

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the repository using the database connection provider.
     *
     * @param databaseConnection the database connection provider
     */
    public PostgreSqlPersonRepository(
            DatabaseConnection databaseConnection
    ) {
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

                return Optional.of(mapPerson(resultSet));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve person from the database.",
                    exception
            );
        }
    }

    /**
     * Retrieves all registered people.
     *
     * @return all people ordered by their name
     */
    @Override
    public List<Person> findAll() {
        List<Person> people = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_QUERY);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                people.add(mapPerson(resultSet));
            }

            return List.copyOf(people);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve people from the database.",
                    exception
            );
        }
    }

    /**
     * Saves a person or updates an existing one.
     *
     * @param person the person to save
     * @return the saved person
     */
    @Override
    public Person save(Person person) {
        Objects.requireNonNull(person, "Person cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(SAVE_QUERY)) {

            statement.setObject(1, person.id());
            statement.setString(2, person.employeeNumber());
            statement.setString(3, person.fullName());

            statement.executeUpdate();

            return person;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save person to the database.",
                    exception
            );
        }
    }

    /**
     * Deletes a person by their identifier.
     *
     * A person cannot be deleted while related database records exist.
     *
     * @param id the person's identifier
     * @return true if a person was deleted, false otherwise
     */
    @Override
    public boolean deleteById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_QUERY)) {

            statement.setObject(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            if ("23503".equals(exception.getSQLState())) {
                throw new IllegalStateException(
                        "Cannot delete this person because related "
                                + "attendance, schedule or incident records exist.",
                        exception
                );
            }

            throw new IllegalStateException(
                    "Could not delete person from the database.",
                    exception
            );
        }
    }

    /**
     * Maps a database row to a person.
     *
     * @param resultSet the query result
     * @return the mapped person
     * @throws SQLException if a database access error occurs
     */
    private Person mapPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("employee_number"),
                resultSet.getString("full_name")
        );
    }
}
