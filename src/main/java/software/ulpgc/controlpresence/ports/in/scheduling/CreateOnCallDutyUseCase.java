
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.OnCallDuty;


public interface CreateOnCallDutyUseCase {

    
    OnCallDuty create(OnCallDuty duty);
}
