
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.Schedule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ConsultScheduleUseCase {

    
    Optional<Schedule> findById(UUID id);

    
    List<Schedule> findAll();
}
