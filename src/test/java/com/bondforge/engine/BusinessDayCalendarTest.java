package com.bondforge.engine;

import com.bondforge.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BusinessDayCalendarTest {

    private ScheduleConventions conventions(
            BusinessDayConvention convention,
            HolidayCalendarType calendar,
            Set<LocalDate> holidays
    ) {
        return new ScheduleConventions(
                StubConvention.NONE,
                convention,
                calendar,
                holidays,
                0
        );
    }

    @Test
    void shouldRecognizeWeekdaysAsBusinessDays() {
        assertTrue(BusinessDayCalendar.isBusinessDay(
                LocalDate.of(2026, 12, 7),
                ScheduleConventions.defaults()
        ));
    }

    @Test
    void shouldRejectSaturdayAndSunday() {
        assertFalse(BusinessDayCalendar.isBusinessDay(
                LocalDate.of(2026, 12, 5),
                ScheduleConventions.defaults()
        ));
        assertFalse(BusinessDayCalendar.isBusinessDay(
                LocalDate.of(2026, 12, 6),
                ScheduleConventions.defaults()
        ));
    }

    @Test
    void shouldAdjustFollowingAcrossWeekend() {
        LocalDate result = BusinessDayCalendar.adjust(
                LocalDate.of(2026, 12, 5),
                conventions(BusinessDayConvention.FOLLOWING,
                        HolidayCalendarType.WEEKENDS_ONLY, Set.of())
        );

        assertEquals(LocalDate.of(2026, 12, 7), result);
    }

    @Test
    void shouldAdjustPrecedingAcrossWeekend() {
        LocalDate result = BusinessDayCalendar.adjust(
                LocalDate.of(2026, 12, 6),
                conventions(BusinessDayConvention.PRECEDING,
                        HolidayCalendarType.WEEKENDS_ONLY, Set.of())
        );

        assertEquals(LocalDate.of(2026, 12, 4), result);
    }

    @Test
    void shouldApplyModifiedFollowingAtMonthEnd() {
        LocalDate result = BusinessDayCalendar.adjust(
                LocalDate.of(2026, 1, 31),
                conventions(BusinessDayConvention.MODIFIED_FOLLOWING,
                        HolidayCalendarType.WEEKENDS_ONLY, Set.of())
        );

        assertEquals(LocalDate.of(2026, 1, 30), result);
    }

    @Test
    void shouldRecognizeCustomHolidays() {
        LocalDate holiday = LocalDate.of(2026, 12, 7);

        ScheduleConventions config = conventions(
                BusinessDayConvention.FOLLOWING,
                HolidayCalendarType.CUSTOM,
                Set.of(holiday)
        );

        assertFalse(BusinessDayCalendar.isBusinessDay(holiday, config));
        assertEquals(LocalDate.of(2026, 12, 8),
                BusinessDayCalendar.adjust(holiday, config));
    }

    @Test
    void shouldKeepUnadjustedDateUnchanged() {
        LocalDate saturday = LocalDate.of(2026, 12, 5);

        assertEquals(saturday, BusinessDayCalendar.adjust(
                saturday,
                ScheduleConventions.defaults()
        ));
    }

    @Test
    void shouldSkipConsecutiveHolidays() {
        LocalDate saturday = LocalDate.of(2026, 12, 5);

        ScheduleConventions config = conventions(
                BusinessDayConvention.FOLLOWING,
                HolidayCalendarType.CUSTOM,
                Set.of(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 8))
        );

        assertEquals(LocalDate.of(2026, 12, 9),
                BusinessDayCalendar.adjust(saturday, config));
    }
}
