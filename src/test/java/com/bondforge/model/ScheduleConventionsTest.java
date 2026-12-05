package com.bondforge.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleConventionsTest {

    @Test
    void shouldProvideSafeDefaults() {
        ScheduleConventions conventions = ScheduleConventions.defaults();

        assertEquals(StubConvention.NONE, conventions.stubConvention());
        assertEquals(BusinessDayConvention.UNADJUSTED, conventions.businessDayConvention());
        assertEquals(HolidayCalendarType.WEEKENDS_ONLY, conventions.holidayCalendarType());
        assertTrue(conventions.holidays().isEmpty());
        assertEquals(0, conventions.exCouponDays());
    }

    @Test
    void shouldAcceptCustomHolidayCalendar() {
        LocalDate holiday = LocalDate.of(2026, 1, 26);

        ScheduleConventions conventions = new ScheduleConventions(
                StubConvention.SHORT_FIRST,
                BusinessDayConvention.FOLLOWING,
                HolidayCalendarType.CUSTOM,
                Set.of(holiday),
                2
        );

        assertTrue(conventions.holidays().contains(holiday));
        assertEquals(2, conventions.exCouponDays());
    }

    @Test
    void shouldDefensivelyCopyHolidaySet() {
        Set<LocalDate> holidays = new HashSet<>();
        holidays.add(LocalDate.of(2026, 1, 26));

        ScheduleConventions conventions = new ScheduleConventions(
                StubConvention.NONE,
                BusinessDayConvention.FOLLOWING,
                HolidayCalendarType.CUSTOM,
                holidays,
                0
        );

        holidays.clear();

        assertEquals(1, conventions.holidays().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> conventions.holidays().clear()
        );
    }

    @Test
    void shouldRejectNegativeExCouponDays() {
        assertThrows(IllegalArgumentException.class, () ->
                new ScheduleConventions(
                        StubConvention.NONE,
                        BusinessDayConvention.UNADJUSTED,
                        HolidayCalendarType.WEEKENDS_ONLY,
                        Set.of(),
                        -1
                )
        );
    }

    @Test
    void shouldRejectHolidaysWithWeekendsOnlyCalendar() {
        assertThrows(IllegalArgumentException.class, () ->
                new ScheduleConventions(
                        StubConvention.NONE,
                        BusinessDayConvention.UNADJUSTED,
                        HolidayCalendarType.WEEKENDS_ONLY,
                        Set.of(LocalDate.of(2026, 1, 26)),
                        0
                )
        );
    }

    @Test
    void shouldRejectNullConfiguration() {
        assertThrows(IllegalArgumentException.class, () ->
                new ScheduleConventions(
                        null,
                        BusinessDayConvention.UNADJUSTED,
                        HolidayCalendarType.WEEKENDS_ONLY,
                        Set.of(),
                        0
                )
        );
    }
}
