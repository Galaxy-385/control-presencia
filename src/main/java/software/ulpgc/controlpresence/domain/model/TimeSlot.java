
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalTime;
import java.util.Objects;


public record TimeSlot(
        LocalTime startTime,
        LocalTime endTime
) {

    
    public TimeSlot {
        Objects.requireNonNull(startTime, "Start time cannot be null");
        Objects.requireNonNull(endTime, "End time cannot be null");

        if (startTime.equals(endTime)) {
            throw new IllegalArgumentException(
                    "Start time and end time cannot be equal"
            );
        }
    }
}
