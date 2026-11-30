
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PostgreSqlAdditionalRepositoriesTest {

    private DatabaseConnection databaseConnection;
    private PostgreSqlScheduleAssignmentRepository assignmentRepository;
    private PostgreSqlOnCallDutyRepository onCallDutyRepository;
    private PostgreSqlIncidentRepository incidentRepository;

    private Person person;
    private ContinuousSchedule schedule;

    @BeforeEach
    void setUp() throws Exception {
        databaseConnection = new DatabaseConnection();

        assignmentRepository =
                new PostgreSqlScheduleAssignmentRepository(databaseConnection);

        onCallDutyRepository =
                new PostgreSqlOnCallDutyRepository(databaseConnection);

        incidentRepository =
                new PostgreSqlIncidentRepository(databaseConnection);

        person = new Person(
                UUID.randomUUID(),
                "TEST-" + UUID.randomUUID(),
                "Test Employee"
        );

        schedule = new ContinuousSchedule(
                UUID.randomUUID(),
                "TEST Schedule",
                new TimeSlot(
                        LocalTime.of(9, 0),
                        LocalTime.of(17, 0)
                ),
                Set.of(
                        java.time.DayOfWeek.MONDAY,
                        java.time.DayOfWeek.TUESDAY
                )
        );

        insertPerson();
        new PostgreSqlScheduleRepository(databaseConnection).save(schedule);
    }

    @AfterEach
    void cleanUp() throws Exception {
        try (Connection connection = databaseConnection.connect()) {
            deleteByPerson(connection, "incidents");
            deleteByPerson(connection, "on_call_duties");
            deleteByPerson(connection, "schedule_assignments");

            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM people WHERE id = ?"
            )) {
                statement.setObject(1, person.id());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM schedules WHERE id = ?"
            )) {
                statement.setObject(1, schedule.id());
                statement.executeUpdate();
            }
        }
    }

    @Test
    void shouldSaveAndFindScheduleAssignment() {
        ScheduleAssignment assignment = createAssignment(
                Optional.of(LocalDate.of(2026, 12, 31))
        );

        assignmentRepository.save(assignment);

        Optional<ScheduleAssignment> result =
                assignmentRepository.findById(assignment.id());

        assertTrue(result.isPresent());
        assertEquals(assignment, result.get());
    }

    @Test
    void shouldFindScheduleAssignmentsByPerson() {
        ScheduleAssignment first = createAssignment(Optional.empty());
        ScheduleAssignment second = createAssignment(
                Optional.of(LocalDate.of(2027, 1, 31))
        );

        assignmentRepository.save(first);
        assignmentRepository.save(second);

        List<ScheduleAssignment> result =
                assignmentRepository.findByPersonId(person.id());

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    @Test
    void shouldSaveScheduleAssignmentWithoutEndDate() {
        ScheduleAssignment assignment = createAssignment(Optional.empty());

        assignmentRepository.save(assignment);

        Optional<ScheduleAssignment> result =
                assignmentRepository.findById(assignment.id());

        assertTrue(result.isPresent());
        assertTrue(result.get().endDate().isEmpty());
    }

    @Test
    void shouldUpdateExistingScheduleAssignment() {
        ScheduleAssignment original = createAssignment(Optional.empty());

        ScheduleAssignment updated = new ScheduleAssignment(
                original.id(),
                person,
                schedule,
                LocalDate.of(2026, 12, 1),
                Optional.of(LocalDate.of(2027, 1, 31))
        );

        assignmentRepository.save(original);
        assignmentRepository.save(updated);

        assertEquals(
                updated,
                assignmentRepository.findById(original.id()).orElseThrow()
        );
    }

    @Test
    void shouldSaveAndFindOnCallDuty() {
        OnCallDuty duty = createOnCallDuty();

        onCallDutyRepository.save(duty);

        Optional<OnCallDuty> result =
                onCallDutyRepository.findById(duty.id());

        assertTrue(result.isPresent());
        assertEquals(duty, result.get());
    }

    @Test
    void shouldFindOnCallDutiesByPerson() {
        OnCallDuty first = createOnCallDuty();
        OnCallDuty second = createOnCallDuty();

        onCallDutyRepository.save(first);
        onCallDutyRepository.save(second);

        List<OnCallDuty> result =
                onCallDutyRepository.findByPersonId(person.id());

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    @Test
    void shouldUpdateExistingOnCallDuty() {
        OnCallDuty original = createOnCallDuty();

        OnCallDuty updated = new OnCallDuty(
                original.id(),
                person,
                LocalDateTime.of(2026, 12, 10, 8, 0),
                LocalDateTime.of(2026, 12, 10, 20, 0)
        );

        onCallDutyRepository.save(original);
        onCallDutyRepository.save(updated);

        assertEquals(
                updated,
                onCallDutyRepository.findById(original.id()).orElseThrow()
        );
    }

    @Test
    void shouldSaveAndFindIncidentsByPerson() {
        Incident incident = createIncident(
                LocalDate.of(2026, 12, 10),
                IncidentType.LATENESS,
                "Late arrival"
        );

        incidentRepository.save(incident);

        List<Incident> result =
                incidentRepository.findByPersonIdOrderByDate(person.id());

        assertEquals(1, result.size());
        assertEquals(incident, result.get(0));
    }

    @Test
    void shouldFindIncidentsWithinDateRange() {
        Incident first = createIncident(
                LocalDate.of(2026, 12, 1),
                IncidentType.LATENESS,
                "Late arrival"
        );

        Incident second = createIncident(
                LocalDate.of(2026, 12, 15),
                IncidentType.ABSENCE,
                "Absence"
        );

        Incident third = createIncident(
                LocalDate.of(2027, 1, 10),
                IncidentType.OTHER,
                "Other incident"
        );

        incidentRepository.save(first);
        incidentRepository.save(second);
        incidentRepository.save(third);

        List<Incident> result =
                incidentRepository.findByPersonIdAndDateBetweenOrderByDate(
                        person.id(),
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31)
                );

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
        assertFalse(result.contains(third));
    }

    @Test
    void shouldUpdateExistingIncident() {
        Incident original = createIncident(
                LocalDate.of(2026, 12, 10),
                IncidentType.LATENESS,
                "Original description"
        );

        Incident updated = new Incident(
                original.id(),
                person,
                LocalDate.of(2026, 12, 11),
                IncidentType.OTHER,
                "Updated description"
        );

        incidentRepository.save(original);
        incidentRepository.save(updated);

        List<Incident> result =
                incidentRepository.findByPersonIdOrderByDate(person.id());

        assertEquals(1, result.size());
        assertEquals(updated, result.get(0));
    }

    private void insertPerson() throws Exception {
        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO people (id, employee_number, full_name)
                     VALUES (?, ?, ?)
                     """)) {

            statement.setObject(1, person.id());
            statement.setString(2, person.employeeNumber());
            statement.setString(3, person.fullName());
            statement.executeUpdate();
        }
    }

    private void deleteByPerson(
            Connection connection,
            String table
    ) throws Exception {
        String sql = "DELETE FROM " + table + " WHERE person_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {
            statement.setObject(1, person.id());
            statement.executeUpdate();
        }
    }

    private ScheduleAssignment createAssignment(Optional<LocalDate> endDate) {
        return new ScheduleAssignment(
                UUID.randomUUID(),
                person,
                schedule,
                LocalDate.of(2026, 12, 1),
                endDate
        );
    }

    private OnCallDuty createOnCallDuty() {
        return new OnCallDuty(
                UUID.randomUUID(),
                person,
                LocalDateTime.of(2026, 12, 10, 8, 0),
                LocalDateTime.of(2026, 12, 10, 16, 0)
        );
    }

    private Incident createIncident(
            LocalDate date,
            IncidentType type,
            String description
    ) {
        return new Incident(
                UUID.randomUUID(),
                person,
                date,
                type,
                description
        );
    }
}
