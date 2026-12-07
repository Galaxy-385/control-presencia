
package software.ulpgc.controlpresence.domain.model;

import java.util.Objects;
import java.util.UUID;


public record Shift(
        UUID id,
        String name,
        TimeSlot timeSlot
) {

    
    public Shift {
        Objects.requireNonNull(id, "Shift ID cannot be null");
        Objects.requireNonNull(name, "Shift name cannot be null");
        Objects.requireNonNull(timeSlot, "Time slot cannot be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "Shift name cannot be blank"
            );
        }
    }
}
