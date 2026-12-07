
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;


public record OnCallDuty(
        UUID id,
        Person person,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime
) {

    
    public OnCallDuty {
        Objects.requireNonNull(id, "On-call duty ID cannot be null");
        Objects.requireNonNull(person, "Person cannot be null");
        Objects.requireNonNull(startDateTime, "Start date and time cannot be null");
        Objects.requireNonNull(endDateTime, "End date and time cannot be null");

        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException(
                    "End date and time must be after start date and time"
            );
        }
    }
}
