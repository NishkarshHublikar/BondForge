package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AccruedInterestCalculatorTest {

    private BondTerms createBond() {
        return new BondTerms(
                "BOND-ACCRUED-001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                2,
                DayCountConvention.ACT_365_FIXED,
                "INR"
        );
    }

    @Test
    void accruedInterestIsZeroOnIssueDate() {
        BigDecimal result = AccruedInterestCalculator.calculate(
                createBond(),
                LocalDate.of(2025, 1, 1)
        );

        assertEquals(0, result.compareTo(BigDecimal.ZERO));
    }

    @Test
    void accruedInterestIsZeroOnCouponDate() {
        BigDecimal result = AccruedInterestCalculator.calculate(
                createBond(),
                LocalDate.of(2025, 7, 1)
        );

        assertEquals(0, result.compareTo(BigDecimal.ZERO));
    }

    @Test
    void calculatesAccruedInterestBetweenCouponDates() {
        BigDecimal result = AccruedInterestCalculator.calculate(
                createBond(),
                LocalDate.of(2025, 10, 1)
        );

        BigDecimal expected = new BigDecimal("20.00");

        assertTrue(
                result.subtract(expected).abs()
                        .compareTo(new BigDecimal("0.000001")) < 0,
                "Expected accrued interest near 20.00 but got " + result
        );
    }

    @Test
    void accruedInterestIsZeroAtMaturity() {
        BigDecimal result = AccruedInterestCalculator.calculate(
                createBond(),
                LocalDate.of(2026, 1, 1)
        );

        assertEquals(0, result.compareTo(BigDecimal.ZERO));
    }

    @Test
    void rejectsValuationDateBeforeIssue() {
        assertThrows(
                IllegalArgumentException.class,
                () -> AccruedInterestCalculator.calculate(
                        createBond(),
                        LocalDate.of(2024, 12, 31)
                )
        );
    }

    @Test
    void rejectsValuationDateAfterMaturity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> AccruedInterestCalculator.calculate(
                        createBond(),
                        LocalDate.of(2026, 1, 2)
                )
        );
    }
}