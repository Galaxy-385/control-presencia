
package software.ulpgc.controlpresence.domain.model;

import java.util.Objects;
import java.util.UUID;


public record Person(
        UUID id,
        String employeeNumber,
        String fullName
) {

    
    public Person {
        Objects.requireNonNull(id, "Person ID cannot be null");
        Objects.requireNonNull(employeeNumber, "Employee number cannot be null");
        Objects.requireNonNull(fullName, "Full name cannot be null");

        if (employeeNumber.isBlank()) {
            throw new IllegalArgumentException("Employee number cannot be blank");
        }

        if (fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
    }
}
