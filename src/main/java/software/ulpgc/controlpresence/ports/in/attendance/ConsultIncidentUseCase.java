
package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.Incident;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


public interface ConsultIncidentUseCase {

    
    List<Incident> consult(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    );
}
