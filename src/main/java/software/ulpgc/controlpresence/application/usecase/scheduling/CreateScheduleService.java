
package software.ulpgc.controlpresence.application.usecase.scheduling;

import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.ports.in.scheduling.CreateScheduleUseCase;
import software.ulpgc.controlpresence.ports.out.ScheduleRepository;

import java.util.Objects;


public class CreateScheduleService implements CreateScheduleUseCase {

    private final ScheduleRepository scheduleRepository;

    
    public CreateScheduleService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = Objects.requireNonNull(
                scheduleRepository,
                "Schedule repository cannot be null"
        );
    }

    
    @Override
    public Schedule create(Schedule schedule) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");

        if (scheduleRepository.findById(schedule.id()).isPresent()) {
            throw new IllegalArgumentException(
                    "A schedule with this ID already exists"
            );
        }

        return scheduleRepository.save(schedule);
    }
}
