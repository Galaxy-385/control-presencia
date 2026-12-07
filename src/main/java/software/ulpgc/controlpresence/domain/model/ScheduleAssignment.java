
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public record ScheduleAssignment(
        UUID id,
        Person person,
        Schedule schedule,
        LocalDate startDate,
        Optional<LocalDate> endDate
) {

    
    public ScheduleAssignment {
        Objects.requireNonNull(id, "Assignment ID cannot be null");
        Objects.requireNonNull(person, "Person cannot be null");
        Objects.requireNonNull(schedule, "Schedule cannot be null");
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");

        if (endDate.isPresent() && endDate.get().isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }
    }
}
