
package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.OnCallDuty;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface OnCallDutyRepository {

    
    OnCallDuty save(OnCallDuty duty);

    
    Optional<OnCallDuty> findById(UUID id);

    
    List<OnCallDuty> findByPersonId(UUID personId);
}
