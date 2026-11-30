
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.ports.out.AttendanceRecordRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * PostgreSQL implementation of the attendance record repository.
 */
public class PostgreSqlAttendanceRecordRepository
        implements AttendanceRecordRepository {

    private static final String FIND_ALL_BY_PERSON_QUERY = """
            SELECT ar.id, ar.date_time, ar.event_type, ar.origin,
                   p.id AS person_id, p.employee_number, p.full_name
            FROM attendance_records ar
            JOIN people p ON ar.person_id = p.id
            WHERE ar.person_id = ?
            ORDER BY ar.date_time
            """;

    private static final String FIND_BY_PERSON_AND_PERIOD_QUERY = """
            SELECT ar.id, ar.date_time, ar.event_type, ar.origin,
                   p.id AS person_id, p.employee_number, p.full_name
            FROM attendance_records ar
            JOIN people p ON ar.person_id = p.id
            WHERE ar.person_id = ?
              AND ar.date_time BETWEEN ? AND ?
            ORDER BY ar.date_time
            """;

    private static final String SAVE_QUERY = """
            INSERT INTO attendance_records (
                id, person_id, date_time, event_type, origin
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the repository using the database connection provider.
     *
     * @param databaseConnection the database connection provider
     */
    public PostgreSqlAttendanceRecordRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = Objects.requireNonNull(
                databaseConnection,
                "Database connection cannot be null"
        );
    }

    /**
     * Finds all attendance records belonging to a person,
     * ordered chronologically.
     *
     * @param personId the person's identifier
     * @return the person's attendance records
     */
    @Override
    public List<AttendanceRecord> findByPersonIdOrderByDateTime(
            UUID personId
    ) {
        Objects.requireNonNull(personId, "Person ID cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_BY_PERSON_QUERY)) {

            statement.setObject(1, personId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAttendanceRecords(resultSet);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve attendance records.",
                    exception
            );
        }
    }

    /**
     * Finds attendance records belonging to a person within a time interval.
     *
     * @param personId the person's identifier
     * @param startDateTime the beginning of the interval
     * @param endDateTime the end of the interval
     * @return the matching attendance records, ordered chronologically
     */
    @Override
    public List<AttendanceRecord>
    findByPersonIdAndDateTimeBetweenOrderByDateTime(
            UUID personId,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        Objects.requireNonNull(personId, "Person ID cannot be null");
        Objects.requireNonNull(startDateTime, "Start date cannot be null");
        Objects.requireNonNull(endDateTime, "End date cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(
                             FIND_BY_PERSON_AND_PERIOD_QUERY
                     )) {

            statement.setObject(1, personId);
            statement.setObject(2, startDateTime);
            statement.setObject(3, endDateTime);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAttendanceRecords(resultSet);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve attendance records for the period.",
                    exception
            );
        }
    }

    /**
     * Saves an attendance record.
     *
     * @param record the attendance record to save
     * @return the saved attendance record
     */
    @Override
    public AttendanceRecord save(AttendanceRecord record) {
        Objects.requireNonNull(record, "Attendance record cannot be null");

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(SAVE_QUERY)) {

            statement.setObject(1, record.id());
            statement.setObject(2, record.person().id());
            statement.setObject(3, record.dateTime());
            statement.setString(4, record.eventType().name());
            statement.setString(5, record.origin());

            statement.executeUpdate();

            return record;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save attendance record.",
                    exception
            );
        }
    }

    /**
     * Maps database rows to attendance records.
     *
     * @param resultSet the query result
     * @return the mapped attendance records
     * @throws SQLException if a database access error occurs
     */
    private List<AttendanceRecord> mapAttendanceRecords(
            ResultSet resultSet
    ) throws SQLException {

        List<AttendanceRecord> records = new ArrayList<>();

        while (resultSet.next()) {
            Person person = new Person(
                    resultSet.getObject("person_id", UUID.class),
                    resultSet.getString("employee_number"),
                    resultSet.getString("full_name")
            );

            AttendanceRecord record = new AttendanceRecord(
                    resultSet.getObject("id", UUID.class),
                    person,
                    resultSet.getTimestamp("date_time").toLocalDateTime(),
                    AttendanceEventType.valueOf(
                            resultSet.getString("event_type")
                    ),
                    resultSet.getString("origin")
            );

            records.add(record);
        }

        return records;
    }
}
