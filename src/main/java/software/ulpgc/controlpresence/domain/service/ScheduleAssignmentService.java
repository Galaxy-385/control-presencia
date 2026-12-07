
package software.ulpgc.controlpresence.domain.service;

import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;

import java.time.LocalDate;
import java.util.Objects;


public class ScheduleAssignmentService {

    
    public boolean isActiveOn(
            ScheduleAssignment assignment,
            LocalDate date
    ) {
        Objects.requireNonNull(assignment, "Assignment cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");

        boolean afterStart = !date.isBefore(assignment.startDate());

        boolean beforeEnd = assignment.endDate()
                .map(endDate -> !date.isAfter(endDate))
                .orElse(true);

        return afterStart && beforeEnd;
    }
}
