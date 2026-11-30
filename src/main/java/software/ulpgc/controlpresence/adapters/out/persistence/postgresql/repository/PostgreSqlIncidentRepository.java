
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.Incident;
import software.ulpgc.controlpresence.domain.model.IncidentType;
import software.ulpgc.controlpresence.ports.out.IncidentRepository;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * PostgreSQL implementation of the incident repository.
 */
public class PostgreSqlIncidentRepository implements IncidentRepository {

    private static final String SAVE_QUERY = """
            INSERT INTO incidents
                (id, person_id, incident_date, incident_type, description)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                person_id = EXCLUDED.person_id,
                incident_date = EXCLUDED.incident_date,
                incident_type = EXCLUDED.incident_type,
                description = EXCLUDED.description
            """;

    private static final String FIND_BY_PERSON_QUERY = """
            SELECT id, person_id, incident_date, incident_type, description
            FROM incidents
            WHERE person_id = ?
            ORDER BY incident_date
            """;

    private static final String FIND_BY_PERSON_AND_DATE_QUERY = """
            SELECT id, person_id, incident_date, incident_type, description
            FROM incidents
            WHERE person_id = ?
              AND incident_date BETWEEN ? AND ?
            ORDER BY incident_date
            """;

    private final DatabaseConnection databaseConnection;
    private final PersonRepository personRepository;

    public PostgreSqlIncidentRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = Objects.requireNonNull(databaseConnection);
        this.personRepository = new PostgreSqlPersonRepository(databaseConnection);
    }

    @Override
    public Incident save(Incident incident) {
        Objects.requireNonNull(incident);

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SAVE_QUERY)) {

            statement.setObject(1, incident.id());
            statement.setObject(2, incident.person().id());
            statement.setObject(3, incident.date());
            statement.setString(4, incident.type().name());
            statement.setString(5, incident.description());

            statement.executeUpdate();
            return incident;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save incident.",
                    exception
            );
        }
    }

    @Override
    public List<Incident> findByPersonIdOrderByDate(UUID personId) {
        Objects.requireNonNull(personId);

        List<Incident> incidents = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_PERSON_QUERY)) {

            statement.setObject(1, personId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    incidents.add(mapIncident(resultSet));
                }
            }

            return List.copyOf(incidents);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve person's incidents.",
                    exception
            );
        }
    }

    @Override
    public List<Incident> findByPersonIdAndDateBetweenOrderByDate(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        Objects.requireNonNull(personId);
        Objects.requireNonNull(startDate);
        Objects.requireNonNull(endDate);

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        List<Incident> incidents = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_PERSON_AND_DATE_QUERY)) {

            statement.setObject(1, personId);
            statement.setObject(2, startDate);
            statement.setObject(3, endDate);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    incidents.add(mapIncident(resultSet));
                }
            }

            return List.copyOf(incidents);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve incidents within the date range.",
                    exception
            );
        }
    }

    private Incident mapIncident(ResultSet resultSet) throws SQLException {
        UUID personId = resultSet.getObject("person_id", UUID.class);

        var person = personRepository.findById(personId)
                .orElseThrow(() -> new IllegalStateException(
                        "Incident person was not found."
                ));

        return new Incident(
                resultSet.getObject("id", UUID.class),
                person,
                resultSet.getObject("incident_date", LocalDate.class),
                IncidentType.valueOf(resultSet.getString("incident_type")),
                resultSet.getString("description")
        );
    }
}
