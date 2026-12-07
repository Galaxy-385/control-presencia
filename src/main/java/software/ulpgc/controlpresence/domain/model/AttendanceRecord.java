
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;


public record AttendanceRecord(
        UUID id,
        Person person,
        LocalDateTime dateTime,
        AttendanceEventType eventType,
        String origin
) {

    
    public AttendanceRecord {
        Objects.requireNonNull(id, "Attendance record ID cannot be null");
        Objects.requireNonNull(person, "Person cannot be null");
        Objects.requireNonNull(dateTime, "Date and time cannot be null");
        Objects.requireNonNull(eventType, "Event type cannot be null");
        Objects.requireNonNull(origin, "Origin cannot be null");

        if (origin.isBlank()) {
            throw new IllegalArgumentException(
                    "Origin cannot be blank"
            );
        }
    }
}