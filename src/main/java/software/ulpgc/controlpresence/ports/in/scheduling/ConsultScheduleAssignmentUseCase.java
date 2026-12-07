
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ConsultScheduleAssignmentUseCase {

    
    Optional<ScheduleAssignment> findById(UUID id);

    
    List<ScheduleAssignment> findByPersonId(UUID personId);
}
