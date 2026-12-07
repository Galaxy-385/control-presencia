
package software.ulpgc.controlpresence.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;


class TimeSlotTest {

    
    @Test
    void shouldCreateTimeSlotWithValidTimes() {
        TimeSlot timeSlot = new TimeSlot(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0)
        );

        assertEquals(LocalTime.of(9, 0), timeSlot.startTime());
        assertEquals(LocalTime.of(17, 0), timeSlot.endTime());
    }

    
    @Test
    void shouldRejectNullStartTime() {
        assertThrows(NullPointerException.class, () ->
                new TimeSlot(null, LocalTime.of(17, 0))
        );
    }

    
    @Test
    void shouldRejectNullEndTime() {
        assertThrows(NullPointerException.class, () ->
                new TimeSlot(LocalTime.of(9, 0), null)
        );
    }

    
    @Test
    void shouldRejectEqualStartAndEndTimes() {
        assertThrows(IllegalArgumentException.class, () ->
                new TimeSlot(
                        LocalTime.of(9, 0),
                        LocalTime.of(9, 0)
                )
        );
    }

    
    @Test
    void shouldAllowTimeSlotCrossingMidnight() {
        TimeSlot timeSlot = new TimeSlot(
                LocalTime.of(22, 0),
                LocalTime.of(6, 0)
        );

        assertEquals(LocalTime.of(22, 0), timeSlot.startTime());
        assertEquals(LocalTime.of(6, 0), timeSlot.endTime());
    }
}