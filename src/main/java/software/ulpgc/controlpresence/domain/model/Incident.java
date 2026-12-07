
package software.ulpgc.controlpresence.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;


public record Incident(
        UUID id,
        Person person,
        LocalDate date,
        IncidentType type,
        String description
) {

    
    public Incident {
        Objects.requireNonNull(id, "Incident ID cannot be null");
        Objects.requireNonNull(person, "Person cannot be null");
        Objects.requireNonNull(date, "Incident date cannot be null");
        Objects.requireNonNull(type, "Incident type cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");

        if (description.isBlank()) {
            throw new IllegalArgumentException(
                    "Incident description cannot be blank"
            );
        }
    }
}