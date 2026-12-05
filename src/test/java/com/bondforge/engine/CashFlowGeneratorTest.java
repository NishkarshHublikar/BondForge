package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowGeneratorTest {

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
    void generatesCorrectNumberOfCashFlows() {
        assertEquals(2, CashFlowGenerator.generate(createBond()).size());
    }

    @Test
    void calculatesCorrectSemiAnnualCoupon() {
        List<CashFlow> flows = CashFlowGenerator.generate(createBond());

        assertEquals(
                0,
                new BigDecimal("40").compareTo(flows.get(0).couponAmount())
        );
    }

    @Test
    void principalIsPaidOnlyAtMaturity() {
        List<CashFlow> flows = CashFlowGenerator.generate(createBond());

        assertEquals(0, BigDecimal.ZERO.compareTo(flows.get(0).principalAmount()));
        assertEquals(0, new BigDecimal("1000").compareTo(flows.get(1).principalAmount()));
    }

    @Test
    void finalCashFlowIncludesCouponAndPrincipal() {
        List<CashFlow> flows = CashFlowGenerator.generate(createBond());

        assertEquals(
                0,
                new BigDecimal("1040").compareTo(flows.get(1).totalAmount())
        );
    }

    @Test
    void cashFlowsAreChronologicallyOrdered() {
        List<CashFlow> flows = CashFlowGenerator.generate(createBond());

        assertTrue(flows.get(0).paymentDate().isBefore(flows.get(1).paymentDate()));
    }

    @Test
    void returnedCashFlowListIsImmutable() {
        List<CashFlow> flows = CashFlowGenerator.generate(createBond());

        assertThrows(
                UnsupportedOperationException.class,
                () -> flows.add(flows.get(0))
        );
    }
    @Test
    void calculatesShortFirstCouponUsingDayCountConvention() {
    BondTerms bond = new BondTerms(
            "BOND-STUB",
            new BigDecimal("1000"),
            new BigDecimal("0.08"),
            LocalDate.of(2025, 2, 1),
            LocalDate.of(2026, 1, 1),
            2,
            DayCountConvention.ACT_365_FIXED,
            "INR"
    );

    List<CashFlow> flows = CashFlowGenerator.generate(bond);

    BigDecimal expectedCoupon = new BigDecimal("1000")
        .multiply(new BigDecimal("0.08"))
        .multiply(
                DayCountCalculator.yearFraction(
                        LocalDate.of(2025, 2, 1),
                        LocalDate.of(2025, 7, 1),
                        DayCountConvention.ACT_365_FIXED
                )
        )
        .setScale(12, java.math.RoundingMode.HALF_EVEN);

    assertEquals(
            0,
            expectedCoupon.compareTo(flows.get(0).couponAmount())
    );
}
}