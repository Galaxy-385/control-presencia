
package software.ulpgc.controlpresence.ports.in.attendance;

import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;

import java.time.LocalDateTime;
import java.util.UUID;


public interface RegisterAttendanceUseCase {

    
    AttendanceRecord register(
            UUID personId,
            AttendanceEventType eventType,
            LocalDateTime dateTime,
            String origin
    );
}
