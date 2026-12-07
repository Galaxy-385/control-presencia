
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.Schedule;


public interface CreateScheduleUseCase {

    
    Schedule create(Schedule schedule);
}
