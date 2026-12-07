
package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.DailyAttendanceSummary;

import java.time.LocalDate;
import java.util.UUID;


public interface ConsultDailyAttendanceSummaryUseCase {

    
    DailyAttendanceSummary consult(UUID personId, LocalDate date);
}
