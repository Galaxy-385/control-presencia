package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.AttendanceRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


public interface ConsultAttendanceUseCase {

    
    List<AttendanceRecord> consult(
            UUID personId,
            LocalDate startDate,
            LocalDate endDate
    );
}