
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.ContinuousSchedule;
import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.domain.model.SplitSchedule;
import software.ulpgc.controlpresence.domain.model.TimeSlot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PostgreSqlScheduleRepositoryTest {

    private DatabaseConnection databaseConnection;
    private PostgreSqlScheduleRepository repository;

    @BeforeEach
    void setUp() {
        databaseConnection = new DatabaseConnection();
        repository = new PostgreSqlScheduleRepository(databaseConnection);
    }

    @AfterEach
    void cleanUp() throws Exception {
        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM schedules WHERE name LIKE 'TEST_%'"
             )) {
            statement.executeUpdate();
        }
    }

    @Test
    void shouldSaveAndFindContinuousSchedule() {
        ContinuousSchedule schedule = new ContinuousSchedule(
                UUID.randomUUID(),
                "TEST_Continuous Schedule",
                new TimeSlot(
                        LocalTime.of(9, 0),
                        LocalTime.of(17, 0)
                ),
                Set.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.WEDNESDAY
                )
        );

        repository.save(schedule);

        Optional<Schedule> result = repository.findById(schedule.id());

        assertTrue(result.isPresent());
        assertEquals(schedule, result.get());
    }

    @Test
    void shouldSaveAndFindSplitSchedule() {
        SplitSchedule schedule = new SplitSchedule(
                UUID.randomUUID(),
                "TEST_Split Schedule",
                List.of(
                        new TimeSlot(
                                LocalTime.of(9, 0),
                                LocalTime.of(13, 0)
                        ),
                        new TimeSlot(
                                LocalTime.of(15, 0),
                                LocalTime.of(19, 0)
                        )
                ),
                Set.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY,
                        DayOfWeek.FRIDAY
                )
        );

        repository.save(schedule);

        Optional<Schedule> result = repository.findById(schedule.id());

        assertTrue(result.isPresent());
        assertEquals(schedule, result.get());
    }

    @Test
    void shouldReturnEmptyWhenScheduleDoesNotExist() {
        Optional<Schedule> result =
                repository.findById(UUID.randomUUID());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllSchedules() {
        ContinuousSchedule continuousSchedule = new ContinuousSchedule(
                UUID.randomUUID(),
                "TEST_Continuous All",
                new TimeSlot(
                        LocalTime.of(8, 0),
                        LocalTime.of(16, 0)
                ),
                Set.of(DayOfWeek.MONDAY)
        );

        SplitSchedule splitSchedule = new SplitSchedule(
                UUID.randomUUID(),
                "TEST_Split All",
                List.of(
                        new TimeSlot(
                                LocalTime.of(8, 0),
                                LocalTime.of(12, 0)
                        ),
                        new TimeSlot(
                                LocalTime.of(14, 0),
                                LocalTime.of(18, 0)
                        )
                ),
                Set.of(DayOfWeek.TUESDAY)
        );

        repository.save(continuousSchedule);
        repository.save(splitSchedule);

        List<Schedule> schedules = repository.findAll();

        assertTrue(schedules.contains(continuousSchedule));
        assertTrue(schedules.contains(splitSchedule));
    }

    @Test
    void shouldUpdateExistingSchedule() {
        UUID id = UUID.randomUUID();

        ContinuousSchedule original = new ContinuousSchedule(
                id,
                "TEST_Original Schedule",
                new TimeSlot(
                        LocalTime.of(9, 0),
                        LocalTime.of(17, 0)
                ),
                Set.of(DayOfWeek.MONDAY)
        );

        ContinuousSchedule updated = new ContinuousSchedule(
                id,
                "TEST_Updated Schedule",
                new TimeSlot(
                        LocalTime.of(8, 0),
                        LocalTime.of(16, 0)
                ),
                Set.of(
                        DayOfWeek.MONDAY,
                        DayOfWeek.TUESDAY
                )
        );

        repository.save(original);
        repository.save(updated);

        Optional<Schedule> result = repository.findById(id);

        assertTrue(result.isPresent());
        assertEquals(updated, result.get());
    }
}
