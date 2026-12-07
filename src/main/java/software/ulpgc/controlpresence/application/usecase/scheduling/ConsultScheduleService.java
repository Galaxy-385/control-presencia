
package software.ulpgc.controlpresence.application.usecase.scheduling;

import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.ports.in.scheduling.ConsultScheduleUseCase;
import software.ulpgc.controlpresence.ports.out.ScheduleRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public class ConsultScheduleService implements ConsultScheduleUseCase {

    private final ScheduleRepository scheduleRepository;

    
    public ConsultScheduleService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = Objects.requireNonNull(
                scheduleRepository,
                "Schedule repository cannot be null"
        );
    }

    
    @Override
    public Optional<Schedule> findById(UUID id) {
        Objects.requireNonNull(id, "Schedule ID cannot be null");
        return scheduleRepository.findById(id);
    }

    
    @Override
    public List<Schedule> findAll() {
        return scheduleRepository.findAll();
    }
}
