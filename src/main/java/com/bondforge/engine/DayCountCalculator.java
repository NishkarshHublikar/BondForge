package com.bondforge.engine;

import com.bondforge.model.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DayCountCalculator {

    private static final int SCALE = 12;

    private DayCountCalculator() {
        // Utility class: no instances required.
    }

    public static BigDecimal yearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention
    ) {

        Objects.requireNonNull(startDate, "Start date is required");
        Objects.requireNonNull(endDate, "End date is required");
        Objects.requireNonNull(convention, "Convention is required");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (startDate.equals(endDate)) {
            return BigDecimal.ZERO.setScale(SCALE);
        }

        return switch (convention) {

            case ACT_360 ->
                    divide(actualDays(startDate, endDate), 360);

            case ACT_365_FIXED ->
                    divide(actualDays(startDate, endDate), 365);

            case THIRTY_360_US ->
                    divide(thirty360US(startDate, endDate), 360);

            case ACT_ACT_ISDA ->
                    actualActualISDA(startDate, endDate);
        };
    }

    private static long actualDays(
            LocalDate start,
            LocalDate end
    ) {
        return ChronoUnit.DAYS.between(start, end);
    }

    private static BigDecimal divide(long numerator, int denominator) {

        return BigDecimal.valueOf(numerator)
                .divide(
                        BigDecimal.valueOf(denominator),
                        SCALE,
                        RoundingMode.HALF_EVEN
                );
    }

    private static long thirty360US(
            LocalDate start,
            LocalDate end
    ) {

        int d1 = start.getDayOfMonth();
        int d2 = end.getDayOfMonth();

        boolean startIsFebruaryEnd =
                start.getMonthValue() == 2 &&
                d1 == YearMonth.from(start).lengthOfMonth();

        boolean endIsFebruaryEnd =
                end.getMonthValue() == 2 &&
                d2 == YearMonth.from(end).lengthOfMonth();

        if (startIsFebruaryEnd) {
            d1 = 30;
        }

        if (endIsFebruaryEnd && startIsFebruaryEnd) {
            d2 = 30;
        }

        if (d1 == 31) {
            d1 = 30;
        }

        if (d2 == 31 && d1 == 30) {
            d2 = 30;
        }

        return (long) (end.getYear() - start.getYear()) * 360
                + (long) (end.getMonthValue() - start.getMonthValue()) * 30
                + d2 - d1;
    }

    private static BigDecimal actualActualISDA(
            LocalDate start,
            LocalDate end
    ) {

        BigDecimal total = BigDecimal.ZERO;

        LocalDate cursor = start;

        while (cursor.isBefore(end)) {

            LocalDate nextYear = LocalDate.of(
                    cursor.getYear() + 1,
                    1,
                    1
            );

            LocalDate segmentEnd =
                    end.isBefore(nextYear) ? end : nextYear;

            long days = actualDays(cursor, segmentEnd);

            int denominator =
                    Year.isLeap(cursor.getYear()) ? 366 : 365;

            BigDecimal segment = divide(days, denominator);

            total = total.add(segment);

            cursor = segmentEnd;
        }

        return total.setScale(SCALE, RoundingMode.HALF_EVEN);
    }
}