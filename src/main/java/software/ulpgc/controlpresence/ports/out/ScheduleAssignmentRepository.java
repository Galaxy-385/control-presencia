
package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ScheduleAssignmentRepository {

    
    ScheduleAssignment save(ScheduleAssignment assignment);

    
    Optional<ScheduleAssignment> findById(UUID id);

    
    List<ScheduleAssignment> findByPersonId(UUID personId);
}
