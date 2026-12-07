
package software.ulpgc.controlpresence.ports.in.scheduling;

import software.ulpgc.controlpresence.domain.model.OnCallDuty;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ConsultOnCallDutyUseCase {

    
    Optional<OnCallDuty> findById(UUID id);

    
    List<OnCallDuty> findByPersonId(UUID personId);
}
