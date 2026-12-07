
package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.Incident;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


public interface IncidentRepository {

    
    Incident save(Incident incident);

    
    List<Incident> findByPersonIdOrderByDate(UUID personId);

    
    List<Incident> findByPersonIdAndDateBetweenOrderByDate(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    );
}
