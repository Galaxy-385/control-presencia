
package software.ulpgc.controlpresence.domain.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


public record AttendancePeriodSummary(
        UUID personId,
        LocalDate startDate,
        LocalDate endDate,
        List<DailyAttendanceSummary> dailySummaries
) {

    
    public AttendancePeriodSummary {
        Objects.requireNonNull(personId, "Person ID cannot be null");
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");
        Objects.requireNonNull(
                dailySummaries,
                "Daily summaries cannot be null"
        );

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        dailySummaries = dailySummaries.stream()
                .sorted(java.util.Comparator.comparing(
                        DailyAttendanceSummary::date
                ))
                .toList();

        if (dailySummaries.stream().anyMatch(summary ->
                !summary.personId().equals(personId)
                        || summary.date().isBefore(startDate)
                        || summary.date().isAfter(endDate)
        )) {
            throw new IllegalArgumentException(
                    "Daily summaries must belong to the person "
                            + "and fall within the specified period"
            );
        }

        if (dailySummaries.stream()
                .map(DailyAttendanceSummary::date)
                .distinct()
                .count() != dailySummaries.size()) {
            throw new IllegalArgumentException(
                    "Daily summaries cannot contain duplicate dates"
            );
        }
    }

    
    public Duration scheduledTime() {
        return dailySummaries.stream()
                .map(DailyAttendanceSummary::scheduledTime)
                .reduce(Duration.ZERO, Duration::plus);
    }

    
    public Duration workedTime() {
        return dailySummaries.stream()
                .map(DailyAttendanceSummary::workedTime)
                .reduce(Duration.ZERO, Duration::plus);
    }

    
    public Duration lateness() {
        return dailySummaries.stream()
                .map(DailyAttendanceSummary::lateness)
                .reduce(Duration.ZERO, Duration::plus);
    }

    
    public Duration earlyDeparture() {
        return dailySummaries.stream()
                .map(DailyAttendanceSummary::earlyDeparture)
                .reduce(Duration.ZERO, Duration::plus);
    }

    
    public long absenceDays() {
        return dailySummaries.stream()
                .filter(DailyAttendanceSummary::absent)
                .count();
    }

    
    public long pendingClockOutDays() {
        return dailySummaries.stream()
                .filter(DailyAttendanceSummary::pendingClockOut)
                .count();
    }
}
