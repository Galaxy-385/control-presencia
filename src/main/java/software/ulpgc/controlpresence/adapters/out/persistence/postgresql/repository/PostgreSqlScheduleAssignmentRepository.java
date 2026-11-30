
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;
import software.ulpgc.controlpresence.ports.out.PersonRepository;
import software.ulpgc.controlpresence.ports.out.ScheduleAssignmentRepository;
import software.ulpgc.controlpresence.ports.out.ScheduleRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * PostgreSQL implementation of the schedule assignment repository.
 */
public class PostgreSqlScheduleAssignmentRepository
        implements ScheduleAssignmentRepository {

    private static final String SAVE_QUERY = """
            INSERT INTO schedule_assignments
                (id, person_id, schedule_id, start_date, end_date)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                person_id = EXCLUDED.person_id,
                schedule_id = EXCLUDED.schedule_id,
                start_date = EXCLUDED.start_date,
                end_date = EXCLUDED.end_date
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT id, person_id, schedule_id, start_date, end_date
            FROM schedule_assignments
            WHERE id = ?
            """;

    private static final String FIND_BY_PERSON_QUERY = """
            SELECT id, person_id, schedule_id, start_date, end_date
            FROM schedule_assignments
            WHERE person_id = ?
            ORDER BY start_date
            """;

    private final DatabaseConnection databaseConnection;
    private final PersonRepository personRepository;
    private final ScheduleRepository scheduleRepository;

    public PostgreSqlScheduleAssignmentRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = Objects.requireNonNull(databaseConnection);
        this.personRepository = new PostgreSqlPersonRepository(databaseConnection);
        this.scheduleRepository = new PostgreSqlScheduleRepository(databaseConnection);
    }

    @Override
    public ScheduleAssignment save(ScheduleAssignment assignment) {
        Objects.requireNonNull(assignment);

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SAVE_QUERY)) {

            statement.setObject(1, assignment.id());
            statement.setObject(2, assignment.person().id());
            statement.setObject(3, assignment.schedule().id());
            statement.setObject(4, assignment.startDate());
            statement.setObject(
                    5,
                    assignment.endDate().orElse(null)
            );

            statement.executeUpdate();
            return assignment;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save schedule assignment.",
                    exception
            );
        }
    }

    @Override
    public Optional<ScheduleAssignment> findById(UUID id) {
        Objects.requireNonNull(id);

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_QUERY)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapAssignment(resultSet));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve schedule assignment.",
                    exception
            );
        }
    }

    @Override
    public List<ScheduleAssignment> findByPersonId(UUID personId) {
        Objects.requireNonNull(personId);

        List<ScheduleAssignment> assignments = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_PERSON_QUERY)) {

            statement.setObject(1, personId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assignments.add(mapAssignment(resultSet));
                }
            }

            return List.copyOf(assignments);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve person's schedule assignments.",
                    exception
            );
        }
    }

    private ScheduleAssignment mapAssignment(ResultSet resultSet)
            throws SQLException {

        UUID personId = resultSet.getObject("person_id", UUID.class);
        UUID scheduleId = resultSet.getObject("schedule_id", UUID.class);

        var person = personRepository.findById(personId)
                .orElseThrow(() -> new IllegalStateException(
                        "Assigned person was not found."
                ));

        var schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalStateException(
                        "Assigned schedule was not found."
                ));

        LocalDate endDate = resultSet.getObject(
                "end_date",
                LocalDate.class
        );

        return new ScheduleAssignment(
                resultSet.getObject("id", UUID.class),
                person,
                schedule,
                resultSet.getObject("start_date", LocalDate.class),
                Optional.ofNullable(endDate)
        );
    }
}
