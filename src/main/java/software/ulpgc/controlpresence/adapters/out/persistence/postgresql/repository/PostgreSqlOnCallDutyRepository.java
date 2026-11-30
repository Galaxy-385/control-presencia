
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.OnCallDuty;
import software.ulpgc.controlpresence.ports.out.OnCallDutyRepository;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * PostgreSQL implementation of the on-call duty repository.
 */
public class PostgreSqlOnCallDutyRepository
        implements OnCallDutyRepository {

    private static final String SAVE_QUERY = """
            INSERT INTO on_call_duties
                (id, person_id, start_date_time, end_date_time)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                person_id = EXCLUDED.person_id,
                start_date_time = EXCLUDED.start_date_time,
                end_date_time = EXCLUDED.end_date_time
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT id, person_id, start_date_time, end_date_time
            FROM on_call_duties
            WHERE id = ?
            """;

    private static final String FIND_BY_PERSON_QUERY = """
            SELECT id, person_id, start_date_time, end_date_time
            FROM on_call_duties
            WHERE person_id = ?
            ORDER BY start_date_time
            """;

    private final DatabaseConnection databaseConnection;
    private final PersonRepository personRepository;

    public PostgreSqlOnCallDutyRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = Objects.requireNonNull(databaseConnection);
        this.personRepository = new PostgreSqlPersonRepository(databaseConnection);
    }

    @Override
    public OnCallDuty save(OnCallDuty duty) {
        Objects.requireNonNull(duty);

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(SAVE_QUERY)) {

            statement.setObject(1, duty.id());
            statement.setObject(2, duty.person().id());
            statement.setTimestamp(
                    3,
                    Timestamp.valueOf(duty.startDateTime())
            );
            statement.setTimestamp(
                    4,
                    Timestamp.valueOf(duty.endDateTime())
            );

            statement.executeUpdate();
            return duty;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save on-call duty.",
                    exception
            );
        }
    }

    @Override
    public Optional<OnCallDuty> findById(UUID id) {
        Objects.requireNonNull(id);

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_QUERY)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapDuty(resultSet));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve on-call duty.",
                    exception
            );
        }
    }

    @Override
    public List<OnCallDuty> findByPersonId(UUID personId) {
        Objects.requireNonNull(personId);

        List<OnCallDuty> duties = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_PERSON_QUERY)) {

            statement.setObject(1, personId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    duties.add(mapDuty(resultSet));
                }
            }

            return List.copyOf(duties);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve person's on-call duties.",
                    exception
            );
        }
    }

    private OnCallDuty mapDuty(ResultSet resultSet) throws SQLException {
        UUID personId = resultSet.getObject("person_id", UUID.class);

        var person = personRepository.findById(personId)
                .orElseThrow(() -> new IllegalStateException(
                        "On-call person was not found."
                ));

        return new OnCallDuty(
                resultSet.getObject("id", UUID.class),
                person,
                resultSet.getTimestamp("start_date_time").toLocalDateTime(),
                resultSet.getTimestamp("end_date_time").toLocalDateTime()
        );
    }
}
