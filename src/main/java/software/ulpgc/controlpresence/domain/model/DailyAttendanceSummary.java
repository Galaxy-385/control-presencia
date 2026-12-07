
package software.ulpgc.controlpresence.domain.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;


public record DailyAttendanceSummary(
        LocalDate date,
        UUID personId,
        Duration scheduledTime,
        Duration workedTime,
        Duration lateness,
        Duration earlyDeparture,
        boolean absent,
        boolean pendingClockOut
) {

    
    public DailyAttendanceSummary {
        Objects.requireNonNull(date, "Date cannot be null");
        Objects.requireNonNull(personId, "Person ID cannot be null");
        Objects.requireNonNull(scheduledTime, "Scheduled time cannot be null");
        Objects.requireNonNull(workedTime, "Worked time cannot be null");
        Objects.requireNonNull(lateness, "Lateness cannot be null");
        Objects.requireNonNull(earlyDeparture, "Early departure cannot be null");

        if (scheduledTime.isNegative()
                || workedTime.isNegative()
                || lateness.isNegative()
                || earlyDeparture.isNegative()) {
            throw new IllegalArgumentException(
                    "Attendance durations cannot be negative"
            );
        }
    }
}
