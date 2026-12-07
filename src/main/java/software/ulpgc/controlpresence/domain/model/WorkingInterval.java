
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;


public record WorkingInterval(
        LocalDateTime startDateTime,
        LocalDateTime endDateTime
) {

    
    public WorkingInterval {
        Objects.requireNonNull(
                startDateTime,
                "Start date and time cannot be null"
        );
        Objects.requireNonNull(
                endDateTime,
                "End date and time cannot be null"
        );

        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException(
                    "End date and time must be after start date and time"
            );
        }
    }
}
