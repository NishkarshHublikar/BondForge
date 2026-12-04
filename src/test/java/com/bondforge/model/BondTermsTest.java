package com.bondforge.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondTermsTest {

    private BondTerms validBond() {

        return new BondTerms(
                "BOND-001",
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2030, 1, 1),
                2,
                DayCountConvention.ACT_365_FIXED,
                "INR"
        );
    }

    @Test
    void shouldCreateValidBond() {

        BondTerms bond = validBond();

        assertEquals("BOND-001", bond.bondId());

        assertEquals(
                new BigDecimal("1000.00"),
                bond.faceValue()
        );

        assertEquals(2, bond.couponFrequency());
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        assertThrows(IllegalArgumentException.class, () ->
                new BondTerms(
                        "BOND-002",
                        new BigDecimal("-100"),
                        new BigDecimal("0.08"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        2,
                        DayCountConvention.ACT_365_FIXED,
                        "INR"
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(IllegalArgumentException.class, () ->
                new BondTerms(
                        "BOND-003",
                        new BigDecimal("1000"),
                        new BigDecimal("-0.05"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        2,
                        DayCountConvention.ACT_365_FIXED,
                        "INR"
                )
        );
    }

    @Test
    void shouldRejectInvalidCouponFrequency() {

        assertThrows(IllegalArgumentException.class, () ->
                new BondTerms(
                        "BOND-004",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        3,
                        DayCountConvention.ACT_365_FIXED,
                        "INR"
                )
        );
    }

    @Test
    void shouldRejectInvalidMaturityDate() {

        assertThrows(IllegalArgumentException.class, () ->
                new BondTerms(
                        "BOND-005",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        LocalDate.of(2030, 1, 1),
                        LocalDate.of(2025, 1, 1),
                        2,
                        DayCountConvention.ACT_365_FIXED,
                        "INR"
                )
        );
    }

    @Test
    void shouldRejectInvalidCurrency() {

        assertThrows(IllegalArgumentException.class, () ->
                new BondTerms(
                        "BOND-006",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2030, 1, 1),
                        2,
                        DayCountConvention.ACT_365_FIXED,
                        "INDIA"
                )
        );
    }
}