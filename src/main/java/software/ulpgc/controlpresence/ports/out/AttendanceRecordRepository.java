package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.AttendanceRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


public interface AttendanceRecordRepository {

    
    List<AttendanceRecord> findByPersonIdOrderByDateTime(UUID personId);

    
    List<AttendanceRecord> findByPersonIdAndDateTimeBetweenOrderByDateTime(
            UUID personId,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    );

    
    AttendanceRecord save(AttendanceRecord record);
}