
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;


public interface CreateScheduleAssignmentUseCase {

    
    ScheduleAssignment create(ScheduleAssignment assignment);
}
