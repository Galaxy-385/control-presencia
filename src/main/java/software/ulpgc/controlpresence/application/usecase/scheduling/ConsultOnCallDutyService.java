
package software.ulpgc.controlpresence.application.usecase.scheduling;

import software.ulpgc.controlpresence.domain.model.OnCallDuty;
import software.ulpgc.controlpresence.ports.in.scheduling.ConsultOnCallDutyUseCase;
import software.ulpgc.controlpresence.ports.out.OnCallDutyRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public class ConsultOnCallDutyService implements ConsultOnCallDutyUseCase {

    private final OnCallDutyRepository onCallDutyRepository;

    
    public ConsultOnCallDutyService(
            OnCallDutyRepository onCallDutyRepository
    ) {
        this.onCallDutyRepository = Objects.requireNonNull(
                onCallDutyRepository,
                "On-call duty repository cannot be null"
        );
    }

    
    @Override
    public Optional<OnCallDuty> findById(UUID id) {
        Objects.requireNonNull(id, "On-call duty ID cannot be null");
        return onCallDutyRepository.findById(id);
    }

    
    @Override
    public List<OnCallDuty> findByPersonId(UUID personId) {
        Objects.requireNonNull(personId, "Person ID cannot be null");
        return onCallDutyRepository.findByPersonId(personId);
    }
}
