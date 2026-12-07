package software.ulpgc.controlpresence.domain.model;

import java.time.DayOfWeek;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


public record ShiftSchedule(
        UUID id,
        String name,
        Map<DayOfWeek, Shift> shiftsByDay
) implements Schedule {

    
    public ShiftSchedule {
        Objects.requireNonNull(id, "Schedule ID cannot be null");
        Objects.requireNonNull(name, "Schedule name cannot be null");
        Objects.requireNonNull(shiftsByDay, "Shifts by day cannot be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "Schedule name cannot be blank"
            );
        }

        if (shiftsByDay.isEmpty()) {
            throw new IllegalArgumentException(
                    "A shift schedule must contain at least one assigned shift"
            );
        }

        shiftsByDay = Map.copyOf(shiftsByDay);
    }
}