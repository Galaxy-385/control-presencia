
package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.Incident;
import software.ulpgc.controlpresence.domain.model.IncidentType;

import java.time.LocalDate;
import java.util.UUID;


public interface RegisterIncidentUseCase {

    
    Incident register(
            UUID personId,
            LocalDate date,
            IncidentType type,
            String description
    );
}
