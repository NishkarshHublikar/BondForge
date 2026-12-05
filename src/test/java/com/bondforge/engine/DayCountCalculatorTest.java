package com.bondforge.engine;

import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    private static final LocalDate START =
            LocalDate.of(2025, 1, 1);

    private static final LocalDate END =
            LocalDate.of(2025, 7, 1);

    @Test
    void shouldCalculateAct360() {

        BigDecimal result = DayCountCalculator.yearFraction(
                START, END, DayCountConvention.ACT_360
        );

        assertEquals(
                new BigDecimal("0.502777777778"),
                result
        );
    }

    @Test
    void shouldCalculateAct365Fixed() {

        BigDecimal result = DayCountCalculator.yearFraction(
                START, END, DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                new BigDecimal("0.495890410959"),
                result
        );
    }

    @Test
    void shouldCalculateThirty360US() {

        BigDecimal result = DayCountCalculator.yearFraction(
                START, END, DayCountConvention.THIRTY_360_US
        );

        assertEquals(
                new BigDecimal("0.500000000000"),
                result
        );
    }

    @Test
    void shouldCalculateActualActualISDA() {

        BigDecimal result = DayCountCalculator.yearFraction(
                START, END, DayCountConvention.ACT_ACT_ISDA
        );

        assertEquals(
                new BigDecimal("0.495890410959"),
                result
        );
    }

    @Test
    void shouldHandleLeapYear() {

        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACT_ACT_ISDA
        );

        assertEquals(
                new BigDecimal("1.000000000000"),
                result
        );
    }

    @Test
    void shouldHandleCrossYearLeapPeriod() {

        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2023, 12, 31),
                LocalDate.of(2024, 1, 2),
                DayCountConvention.ACT_ACT_ISDA
        );

        BigDecimal expected =
                new BigDecimal("0.002739726027")
                        .add(new BigDecimal("0.002732240437"));

        assertEquals(expected, result);
    }

    @Test
    void shouldReturnZeroForSameDates() {

        BigDecimal result = DayCountCalculator.yearFraction(
                START, START, DayCountConvention.ACT_360
        );

        assertEquals(BigDecimal.ZERO.setScale(12), result);
    }

    @Test
    void shouldRejectReverseDateRange() {

        assertThrows(
                IllegalArgumentException.class,
                () -> DayCountCalculator.yearFraction(
                        END, START, DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void shouldRejectNullConvention() {

        assertThrows(
                NullPointerException.class,
                () -> DayCountCalculator.yearFraction(
                        START, END, null
                )
        );
    }
}