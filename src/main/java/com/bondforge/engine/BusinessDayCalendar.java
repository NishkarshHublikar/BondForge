package com.bondforge.engine;

import com.bondforge.model.BusinessDayConvention;
import com.bondforge.model.HolidayCalendarType;
import com.bondforge.model.ScheduleConventions;

import java.time.LocalDate;
import java.util.Objects;

public final class BusinessDayCalendar {

    private BusinessDayCalendar() {
    }

    public static boolean isBusinessDay(
            LocalDate date,
            ScheduleConventions conventions
    ) {
        Objects.requireNonNull(date, "Date is required");
        Objects.requireNonNull(conventions, "Schedule conventions are required");

        boolean weekend = date.getDayOfWeek().getValue() >= 6;
        boolean customHoliday =
                conventions.holidayCalendarType() == HolidayCalendarType.CUSTOM
                && conventions.holidays().contains(date);

        return !weekend && !customHoliday;
    }

    public static LocalDate adjust(
            LocalDate date,
            ScheduleConventions conventions
    ) {
        Objects.requireNonNull(date, "Date is required");
        Objects.requireNonNull(conventions, "Schedule conventions are required");

        BusinessDayConvention convention = conventions.businessDayConvention();

        if (convention == BusinessDayConvention.UNADJUSTED
                || isBusinessDay(date, conventions)) {
            return date;
        }

        return switch (convention) {
            case UNADJUSTED -> date;
            case FOLLOWING -> following(date, conventions);
            case PRECEDING -> preceding(date, conventions);
            case MODIFIED_FOLLOWING -> {
                LocalDate following = following(date, conventions);

                if (following.getMonth() != date.getMonth()
                        || following.getYear() != date.getYear()) {
                    yield preceding(date, conventions);
                }

                yield following;
            }
        };
    }

    private static LocalDate following(
            LocalDate date,
            ScheduleConventions conventions
    ) {
        LocalDate adjusted = date;

        while (!isBusinessDay(adjusted, conventions)) {
            adjusted = adjusted.plusDays(1);
        }

        return adjusted;
    }

    private static LocalDate preceding(
            LocalDate date,
            ScheduleConventions conventions
    ) {
        LocalDate adjusted = date;

        while (!isBusinessDay(adjusted, conventions)) {
            adjusted = adjusted.minusDays(1);
        }

        return adjusted;
    }
}
