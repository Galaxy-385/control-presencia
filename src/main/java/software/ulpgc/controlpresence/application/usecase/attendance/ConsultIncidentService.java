
package software.ulpgc.controlpresence.application.usecase.attendance;

import software.ulpgc.controlpresence.domain.model.Incident;
import software.ulpgc.controlpresence.ports.in.attendance.ConsultIncidentUseCase;
import software.ulpgc.controlpresence.ports.out.IncidentRepository;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


public class ConsultIncidentService implements ConsultIncidentUseCase {

    private final PersonRepository personRepository;
    private final IncidentRepository incidentRepository;

    
    public ConsultIncidentService(
            PersonRepository personRepository,
            IncidentRepository incidentRepository
    ) {
        this.personRepository = Objects.requireNonNull(
                personRepository,
                "Person repository cannot be null"
        );
        this.incidentRepository = Objects.requireNonNull(
                incidentRepository,
                "Incident repository cannot be null"
        );
    }

    
    @Override
    public List<Incident> consult(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        Objects.requireNonNull(personId, "Person ID cannot be null");
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        personRepository.findById(personId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Person not found: " + personId
                ));

        return incidentRepository
                .findByPersonIdAndDateBetweenOrderByDate(
                        personId,
                        startDate,
                        endDate
                );
    }
}
