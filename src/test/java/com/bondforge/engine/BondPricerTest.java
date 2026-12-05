package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricerTest {

    private BondTerms createBond() {
        return new BondTerms(
                "BOND-001",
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
    void calculatesPresentValueAtTenPercentYield() {
        BondPrice result = BondPricer.price(
                createBond(),
                LocalDate.of(2025, 1, 1),
                new BigDecimal("0.10")
        );

        BigDecimal expected = new BigDecimal("981.42117552");

        assertTrue(
                result.presentValue().subtract(expected).abs()
                        .compareTo(new BigDecimal("0.00000001")) < 0
        );
    }

    @Test
    void zeroYieldReturnsSumOfFutureCashFlows() {
        BondPrice result = BondPricer.price(
                createBond(),
                LocalDate.of(2025, 1, 1),
                BigDecimal.ZERO
        );

        assertEquals(
                0,
                new BigDecimal("1080.00000000")
                        .compareTo(result.presentValue())
        );
    }

    @Test
    void excludesCashFlowsAlreadyPaid() {
        BondPrice result = BondPricer.price(
                createBond(),
                LocalDate.of(2025, 7, 1),
                new BigDecimal("0.10")
        );

        assertEquals(1, result.cashFlowCount());
        assertTrue(result.presentValue().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void valuationAtMaturityReturnsZero() {
        BondPrice result = BondPricer.price(
                createBond(),
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.10")
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(result.presentValue()));
        assertEquals(0, result.cashFlowCount());
    }

    @Test
    void rejectsValuationDateBeforeIssue() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BondPricer.price(
                        createBond(),
                        LocalDate.of(2024, 12, 31),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void rejectsYieldAtOrBelowInvalidCompoundingBoundary() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BondPricer.price(
                        createBond(),
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("-2.0")
                )
        );
    }

    @Test
    void returnsBondCurrency() {
        BondPrice result = BondPricer.price(
                createBond(),
                LocalDate.of(2025, 1, 1),
                new BigDecimal("0.10")
        );

        assertEquals("INR", result.currency());
    }
}