
package software.ulpgc.controlpresence.application.usecase.scheduling;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;
import software.ulpgc.controlpresence.ports.in.scheduling.CreateScheduleAssignmentUseCase;
import software.ulpgc.controlpresence.ports.out.PersonRepository;
import software.ulpgc.controlpresence.ports.out.ScheduleAssignmentRepository;
import software.ulpgc.controlpresence.ports.out.ScheduleRepository;

import java.util.Objects;



public class CreateScheduleAssignmentService implements CreateScheduleAssignmentUseCase {

    private final PersonRepository personRepository;
    private final ScheduleRepository scheduleRepository;
    private final ScheduleAssignmentRepository assignmentRepository;

    
    public CreateScheduleAssignmentService(
            PersonRepository personRepository,
            ScheduleRepository scheduleRepository,
            ScheduleAssignmentRepository assignmentRepository
    ) {
        this.personRepository = Objects.requireNonNull(personRepository);
        this.scheduleRepository = Objects.requireNonNull(scheduleRepository);
        this.assignmentRepository = Objects.requireNonNull(assignmentRepository);
    }

    
    @Override
    public ScheduleAssignment create(ScheduleAssignment assignment) {
        Objects.requireNonNull(assignment, "Assignment cannot be null");

        if (personRepository.findById(assignment.person().id()).isEmpty()) {
            throw new IllegalArgumentException("Person does not exist");
        }

        if (scheduleRepository.findById(assignment.schedule().id()).isEmpty()) {
            throw new IllegalArgumentException("Schedule does not exist");
        }

        if (assignmentRepository.findById(assignment.id()).isPresent()) {
            throw new IllegalArgumentException("Assignment ID already exists");
        }

        boolean overlappingAssignment = assignmentRepository
                .findByPersonId(assignment.person().id())
                .stream()
                .anyMatch(existing -> overlaps(existing, assignment));

        if (overlappingAssignment) {
            throw new IllegalArgumentException(
                    "The person already has an assignment during this period"
            );
        }

        return assignmentRepository.save(assignment);
    }

    private boolean overlaps(
            ScheduleAssignment first,
            ScheduleAssignment second
    ) {
        return !first.endDate().map(end -> end.isBefore(second.startDate())).orElse(false)
                && !second.endDate().map(end -> end.isBefore(first.startDate())).orElse(false);
    }
}
