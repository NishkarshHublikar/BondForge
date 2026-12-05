package com.bondforge.model;

import java.time.LocalDate;
import java.util.Set;

public record ScheduleConventions(
        StubConvention stubConvention,
        BusinessDayConvention businessDayConvention,
        HolidayCalendarType holidayCalendarType,
        Set<LocalDate> holidays,
        int exCouponDays
) {
    public ScheduleConventions {
        if (stubConvention == null ||
                businessDayConvention == null ||
                holidayCalendarType == null ||
                holidays == null) {
            throw new IllegalArgumentException("Schedule conventions cannot be null");
        }

        if (exCouponDays < 0) {
            throw new IllegalArgumentException("Ex-coupon days cannot be negative");
        }

        if (holidayCalendarType == HolidayCalendarType.WEEKENDS_ONLY
                && !holidays.isEmpty()) {
            throw new IllegalArgumentException(
                    "Custom holidays require CUSTOM calendar type"
            );
        }

        holidays = Set.copyOf(holidays);
    }

    public static ScheduleConventions defaults() {
        return new ScheduleConventions(
                StubConvention.NONE,
                BusinessDayConvention.UNADJUSTED,
                HolidayCalendarType.WEEKENDS_ONLY,
                Set.of(),
                0
        );
    }
}
