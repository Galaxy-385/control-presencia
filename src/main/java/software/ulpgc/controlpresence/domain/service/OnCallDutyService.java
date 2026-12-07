
package software.ulpgc.controlpresence.domain.service;

import software.ulpgc.controlpresence.domain.model.OnCallDuty;

import java.time.LocalDateTime;
import java.util.Objects;


public class OnCallDutyService {

    
    public boolean isActiveAt(
            OnCallDuty duty,
            LocalDateTime dateTime
    ) {
        Objects.requireNonNull(duty, "On-call duty cannot be null");
        Objects.requireNonNull(dateTime, "Date and time cannot be null");

        return !dateTime.isBefore(duty.startDateTime())
                && dateTime.isBefore(duty.endDateTime());
    }
}
