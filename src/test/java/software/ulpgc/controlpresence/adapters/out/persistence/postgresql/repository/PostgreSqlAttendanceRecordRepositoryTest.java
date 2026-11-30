
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;
import software.ulpgc.controlpresence.domain.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the PostgreSQL implementation of the attendance record repository.
 */
class PostgreSqlAttendanceRecordRepositoryTest {

    private final DatabaseConnection databaseConnection =
            new DatabaseConnection();

    private final PostgreSqlAttendanceRecordRepository repository =
            new PostgreSqlAttendanceRecordRepository(databaseConnection);

    @Test
    void shouldSaveAndFindAttendanceRecords() throws Exception {
        UUID personId = UUID.randomUUID();
        String employeeNumber = "TEST-" + UUID.randomUUID();

        Person person = new Person(
                personId,
                employeeNumber,
                "Test Employee"
        );

        LocalDateTime firstDateTime =
                LocalDateTime.of(2026, 11, 30, 9, 0);

        LocalDateTime secondDateTime =
                LocalDateTime.of(2026, 11, 30, 17, 0);

        LocalDateTime outsideDateTime =
                LocalDateTime.of(2026, 12, 1, 9, 0);

        AttendanceRecord clockIn = new AttendanceRecord(
                UUID.randomUUID(),
                person,
                firstDateTime,
                AttendanceEventType.CLOCK_IN,
                "TEST"
        );

        AttendanceRecord clockOut = new AttendanceRecord(
                UUID.randomUUID(),
                person,
                secondDateTime,
                AttendanceEventType.CLOCK_OUT,
                "TEST"
        );

        AttendanceRecord nextDayClockIn = new AttendanceRecord(
                UUID.randomUUID(),
                person,
                outsideDateTime,
                AttendanceEventType.CLOCK_IN,
                "TEST"
        );

        try {
            insertPerson(person);

            repository.save(clockIn);
            repository.save(clockOut);
            repository.save(nextDayClockIn);

            List<AttendanceRecord> allRecords =
                    repository.findByPersonIdOrderByDateTime(personId);

            assertEquals(
                    List.of(clockIn, clockOut, nextDayClockIn),
                    allRecords
            );

            List<AttendanceRecord> periodRecords =
                    repository
                            .findByPersonIdAndDateTimeBetweenOrderByDateTime(
                                    personId,
                                    firstDateTime,
                                    secondDateTime
                            );

            assertEquals(
                    List.of(clockIn, clockOut),
                    periodRecords
            );

        } finally {
            deletePerson(personId);
        }
    }

    private void insertPerson(Person person) throws Exception {
        String query = """
                INSERT INTO people (id, employee_number, full_name)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setObject(1, person.id());
            statement.setString(2, person.employeeNumber());
            statement.setString(3, person.fullName());

            statement.executeUpdate();
        }
    }


    private void deletePerson(UUID personId) throws Exception {
        String deleteAttendanceQuery = """
            DELETE FROM attendance_records
            WHERE person_id = ?
            """;

        String deletePersonQuery = """
            DELETE FROM people
            WHERE id = ?
            """;

        try (Connection connection = databaseConnection.connect()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                             connection.prepareStatement(deleteAttendanceQuery)) {

                    statement.setObject(1, personId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deletePersonQuery)) {

                    statement.setObject(1, personId);
                    statement.executeUpdate();
                }

                connection.commit();

            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

}
