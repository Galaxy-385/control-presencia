
package software.ulpgc.controlpresence.domain.model;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;


public record SplitSchedule(
        UUID id,
        String name,
        List<TimeSlot> timeSlots,
        Set<DayOfWeek> workingDays
) implements Schedule {

    private static final int MINUTES_PER_DAY = 24 * 60;

    
    public SplitSchedule {
        Objects.requireNonNull(id, "Schedule ID cannot be null");
        Objects.requireNonNull(name, "Schedule name cannot be null");
        Objects.requireNonNull(timeSlots, "Time slots cannot be null");
        Objects.requireNonNull(workingDays, "Working days cannot be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "Schedule name cannot be blank"
            );
        }

        if (timeSlots.isEmpty()) {
            throw new IllegalArgumentException(
                    "A split schedule must contain at least one time slot"
            );
        }

        if (workingDays.isEmpty()) {
            throw new IllegalArgumentException(
                    "A split schedule must have at least one working day"
            );
        }

        timeSlots = List.copyOf(timeSlots);
        workingDays = Set.copyOf(workingDays);

        validateTimeSlots(timeSlots);
    }

    
    private static void validateTimeSlots(List<TimeSlot> timeSlots) {
        for (int i = 0; i < timeSlots.size(); i++) {
            TimeSlot first = timeSlots.get(i);

            int firstStart = toMinutes(first.startTime());
            int firstEnd = toMinutes(first.endTime());

            if (firstEnd <= firstStart) {
                firstEnd += MINUTES_PER_DAY;
            }

            for (int j = i + 1; j < timeSlots.size(); j++) {
                TimeSlot second = timeSlots.get(j);

                int secondStart = toMinutes(second.startTime());
                int secondEnd = toMinutes(second.endTime());

                if (secondEnd <= secondStart) {
                    secondEnd += MINUTES_PER_DAY;
                }

                for (int offset = -MINUTES_PER_DAY;
                     offset <= MINUTES_PER_DAY;
                     offset += MINUTES_PER_DAY) {

                    int shiftedStart = secondStart + offset;
                    int shiftedEnd = secondEnd + offset;

                    if (firstStart < shiftedEnd
                            && shiftedStart < firstEnd) {
                        throw new IllegalArgumentException(
                                "Split schedule time slots cannot overlap"
                        );
                    }
                }
            }
        }
    }

    
    private static int toMinutes(java.time.LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }
}
