package software.ulpgc.controlpresence.domain.service;

import software.ulpgc.controlpresence.domain.model.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Objects;


public class ScheduleWorkingTimeCalculator {

    
    public Duration calculate(ContinuousSchedule schedule) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");
        return calculateTimeSlot(schedule.timeSlot());
    }

    
    public Duration calculate(ContinuousSchedule schedule, DayOfWeek day) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");
        Objects.requireNonNull(day, "Day cannot be null");

        return schedule.workingDays().contains(day)
                ? calculate(schedule)
                : Duration.ZERO;
    }

    
    public Duration calculate(SplitSchedule schedule) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");

        return schedule.timeSlots()
                .stream()
                .map(this::calculateTimeSlot)
                .reduce(Duration.ZERO, Duration::plus);
    }

    
    public Duration calculate(SplitSchedule schedule, DayOfWeek day) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");
        Objects.requireNonNull(day, "Day cannot be null");

        return schedule.workingDays().contains(day)
                ? calculate(schedule)
                : Duration.ZERO;
    }

    
    public Duration calculate(Shift shift) {
        Objects.requireNonNull(shift, "Shift cannot be null");
        return calculateTimeSlot(shift.timeSlot());
    }

    
    public Duration calculate(ShiftSchedule schedule, DayOfWeek day) {
        Objects.requireNonNull(schedule, "Schedule cannot be null");
        Objects.requireNonNull(day, "Day cannot be null");

        Shift shift = schedule.shiftsByDay().get(day);

        return shift == null
                ? Duration.ZERO
                : calculate(shift);
    }

    
    private Duration calculateTimeSlot(
            software.ulpgc.controlpresence.domain.model.TimeSlot timeSlot
    ) {
        Duration duration = Duration.between(
                timeSlot.startTime(),
                timeSlot.endTime()
        );

        if (duration.isNegative()) {
            duration = duration.plusDays(1);
        }

        return duration;
    }
}