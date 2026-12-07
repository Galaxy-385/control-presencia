
package software.ulpgc.controlpresence.domain.service;

import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;

import java.time.Duration;
import java.util.Objects;


public class AttendanceCalculator {

    
    public Duration calculateWorkedTime(
            AttendanceRecord clockIn,
            AttendanceRecord clockOut
    ) {
        Objects.requireNonNull(clockIn, "Clock-in record cannot be null");
        Objects.requireNonNull(clockOut, "Clock-out record cannot be null");

        if (clockIn.eventType() != AttendanceEventType.CLOCK_IN) {
            throw new IllegalArgumentException(
                    "First record must be a clock-in event"
            );
        }

        if (clockOut.eventType() != AttendanceEventType.CLOCK_OUT) {
            throw new IllegalArgumentException(
                    "Second record must be a clock-out event"
            );
        }

        if (!clockIn.person().id().equals(clockOut.person().id())) {
            throw new IllegalArgumentException(
                    "Attendance records must belong to the same person"
            );
        }

        if (!clockOut.dateTime().isAfter(clockIn.dateTime())) {
            throw new IllegalArgumentException(
                    "Clock-out time must be after clock-in time"
            );
        }

        return Duration.between(
                clockIn.dateTime(),
                clockOut.dateTime()
        );
    }
}
