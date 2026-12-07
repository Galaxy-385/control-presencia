
package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.AttendancePeriodSummary;

import java.time.LocalDate;
import java.util.UUID;


public interface ConsultAttendancePeriodSummaryUseCase {

    
    AttendancePeriodSummary consult(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    );
}
