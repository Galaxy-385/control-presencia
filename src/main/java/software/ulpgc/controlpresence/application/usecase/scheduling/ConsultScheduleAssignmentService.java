
package software.ulpgc.controlpresence.application.usecase.scheduling;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;
import software.ulpgc.controlpresence.ports.in.scheduling.ConsultScheduleAssignmentUseCase;
import software.ulpgc.controlpresence.ports.out.ScheduleAssignmentRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public class ConsultScheduleAssignmentService implements ConsultScheduleAssignmentUseCase {

    private final ScheduleAssignmentRepository assignmentRepository;

    
    public ConsultScheduleAssignmentService(
            ScheduleAssignmentRepository assignmentRepository
    ) {
        this.assignmentRepository = Objects.requireNonNull(
                assignmentRepository,
                "Assignment repository cannot be null"
        );
    }

    
    @Override
    public Optional<ScheduleAssignment> findById(UUID id) {
        Objects.requireNonNull(id, "Assignment ID cannot be null");
        return assignmentRepository.findById(id);
    }

    
    @Override
    public List<ScheduleAssignment> findByPersonId(UUID personId) {
        Objects.requireNonNull(personId, "Person ID cannot be null");
        return assignmentRepository.findByPersonId(personId);
    }
}
