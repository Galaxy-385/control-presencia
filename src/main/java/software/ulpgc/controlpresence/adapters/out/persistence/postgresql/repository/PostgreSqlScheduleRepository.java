
package software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.domain.model.ContinuousSchedule;
import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.domain.model.SplitSchedule;
import software.ulpgc.controlpresence.domain.model.TimeSlot;
import software.ulpgc.controlpresence.ports.out.ScheduleRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * PostgreSQL implementation of the schedule repository.
 */
public class PostgreSqlScheduleRepository implements ScheduleRepository {

    private static final String SAVE_SCHEDULE_QUERY = """
            INSERT INTO schedules (id, name, schedule_type)
            VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE
            SET name = EXCLUDED.name,
                schedule_type = EXCLUDED.schedule_type
            """;

    private static final String DELETE_TIME_SLOTS_QUERY = """
            DELETE FROM schedule_time_slots
            WHERE schedule_id = ?
            """;

    private static final String DELETE_WORKING_DAYS_QUERY = """
            DELETE FROM schedule_working_days
            WHERE schedule_id = ?
            """;

    private static final String INSERT_TIME_SLOT_QUERY = """
            INSERT INTO schedule_time_slots (
                id, schedule_id, slot_order, start_time, end_time
            )
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String INSERT_WORKING_DAY_QUERY = """
            INSERT INTO schedule_working_days (schedule_id, day_of_week)
            VALUES (?, ?)
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT id, name, schedule_type
            FROM schedules
            WHERE id = ?
            """;

    private static final String FIND_ALL_QUERY = """
            SELECT id
            FROM schedules
            ORDER BY name
            """;

    private static final String FIND_TIME_SLOTS_QUERY = """
            SELECT start_time, end_time
            FROM schedule_time_slots
            WHERE schedule_id = ?
            ORDER BY slot_order
            """;

    private static final String FIND_WORKING_DAYS_QUERY = """
            SELECT day_of_week
            FROM schedule_working_days
            WHERE schedule_id = ?
            """;

    private final DatabaseConnection databaseConnection;

    /**
     * Creates the repository using the database connection provider.
     *
     * @param databaseConnection the database connection provider
     */
    public PostgreSqlScheduleRepository(
            DatabaseConnection databaseConnection
    ) {
        this.databaseConnection = Objects.requireNonNull(
                databaseConnection,
                "Database connection cannot be null"
        );
    }

    /**
     * Saves or updates a working schedule and its associated information.
     *
     * @param schedule the schedule to save
     * @return the saved schedule
     */
    @Override
    public Schedule save(Schedule schedule) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");

        String scheduleType;
        List<TimeSlot> timeSlots;

        if (schedule instanceof ContinuousSchedule continuousSchedule) {
            scheduleType = "CONTINUOUS";
            timeSlots = List.of(continuousSchedule.timeSlot());

        } else if (schedule instanceof SplitSchedule splitSchedule) {
            scheduleType = "SPLIT";
            timeSlots = splitSchedule.timeSlots();

        } else {
            throw new IllegalArgumentException(
                    "Unsupported schedule type: " + schedule.getClass().getName()
            );
        }

        try (Connection connection = databaseConnection.connect()) {
            connection.setAutoCommit(false);

            try {
                saveScheduleInformation(
                        connection,
                        schedule,
                        scheduleType
                );

                deleteAssociatedInformation(connection, schedule.id());

                saveTimeSlots(connection, schedule.id(), timeSlots);
                saveWorkingDays(connection, schedule);

                connection.commit();
                return schedule;

            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not save schedule in the database.",
                    exception
            );
        }
    }

    /**
     * Finds a working schedule by its identifier.
     *
     * @param id the schedule identifier
     * @return an optional containing the schedule if found
     */
    @Override
    public Optional<Schedule> findById(UUID id) {
        Objects.requireNonNull(id, "Schedule ID cannot be null");

        try (Connection connection = databaseConnection.connect()) {
            return findById(connection, id);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve schedule from the database.",
                    exception
            );
        }
    }

    /**
     * Retrieves all registered working schedules.
     *
     * @return all registered schedules
     */
    @Override
    public List<Schedule> findAll() {
        List<Schedule> schedules = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_QUERY);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                UUID id = resultSet.getObject("id", UUID.class);

                findById(connection, id).ifPresent(schedules::add);
            }

            return List.copyOf(schedules);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve schedules from the database.",
                    exception
            );
        }
    }

    private void saveScheduleInformation(
            Connection connection,
            Schedule schedule,
            String scheduleType
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(SAVE_SCHEDULE_QUERY)) {

            statement.setObject(1, schedule.id());
            statement.setString(2, schedule.name());
            statement.setString(3, scheduleType);
            statement.executeUpdate();
        }
    }

    private void deleteAssociatedInformation(
            Connection connection,
            UUID scheduleId
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(DELETE_TIME_SLOTS_QUERY)) {

            statement.setObject(1, scheduleId);
            statement.executeUpdate();
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(DELETE_WORKING_DAYS_QUERY)) {

            statement.setObject(1, scheduleId);
            statement.executeUpdate();
        }
    }

    private void saveTimeSlots(
            Connection connection,
            UUID scheduleId,
            List<TimeSlot> timeSlots
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(INSERT_TIME_SLOT_QUERY)) {

            for (int i = 0; i < timeSlots.size(); i++) {
                TimeSlot timeSlot = timeSlots.get(i);

                statement.setObject(1, UUID.randomUUID());
                statement.setObject(2, scheduleId);
                statement.setInt(3, i);
                statement.setObject(4, timeSlot.startTime());
                statement.setObject(5, timeSlot.endTime());

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private void saveWorkingDays(
            Connection connection,
            Schedule schedule
    ) throws SQLException {

        Set<DayOfWeek> workingDays;

        if (schedule instanceof ContinuousSchedule continuousSchedule) {
            workingDays = continuousSchedule.workingDays();

        } else if (schedule instanceof SplitSchedule splitSchedule) {
            workingDays = splitSchedule.workingDays();

        } else {
            throw new IllegalArgumentException(
                    "Unsupported schedule type: " + schedule.getClass().getName()
            );
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(INSERT_WORKING_DAY_QUERY)) {

            for (DayOfWeek day : workingDays) {
                statement.setObject(1, schedule.id());
                statement.setString(2, day.name());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private Optional<Schedule> findById(
            Connection connection,
            UUID id
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID_QUERY)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                String name = resultSet.getString("name");
                String scheduleType = resultSet.getString("schedule_type");

                List<TimeSlot> timeSlots = findTimeSlots(connection, id);
                Set<DayOfWeek> workingDays = findWorkingDays(connection, id);

                return Optional.of(
                        createSchedule(
                                id,
                                name,
                                scheduleType,
                                timeSlots,
                                workingDays
                        )
                );
            }
        }
    }

    private List<TimeSlot> findTimeSlots(
            Connection connection,
            UUID scheduleId
    ) throws SQLException {

        List<TimeSlot> timeSlots = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(FIND_TIME_SLOTS_QUERY)) {

            statement.setObject(1, scheduleId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    LocalTime startTime =
                            resultSet.getObject("start_time", LocalTime.class);

                    LocalTime endTime =
                            resultSet.getObject("end_time", LocalTime.class);

                    timeSlots.add(new TimeSlot(startTime, endTime));
                }
            }
        }

        return timeSlots;
    }

    private Set<DayOfWeek> findWorkingDays(
            Connection connection,
            UUID scheduleId
    ) throws SQLException {

        Set<DayOfWeek> workingDays = new HashSet<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(FIND_WORKING_DAYS_QUERY)) {

            statement.setObject(1, scheduleId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    workingDays.add(
                            DayOfWeek.valueOf(
                                    resultSet.getString("day_of_week")
                            )
                    );
                }
            }
        }

        return workingDays;
    }

    private Schedule createSchedule(
            UUID id,
            String name,
            String scheduleType,
            List<TimeSlot> timeSlots,
            Set<DayOfWeek> workingDays
    ) {

        return switch (scheduleType) {
            case "CONTINUOUS" -> {
                if (timeSlots.size() != 1) {
                    throw new IllegalStateException(
                            "A continuous schedule must contain exactly one time slot."
                    );
                }

                yield new ContinuousSchedule(
                        id,
                        name,
                        timeSlots.get(0),
                        workingDays
                );
            }

            case "SPLIT" -> new SplitSchedule(
                    id,
                    name,
                    timeSlots,
                    workingDays
            );

            default -> throw new IllegalStateException(
                    "Unknown schedule type: " + scheduleType
            );
        };
    }
}
