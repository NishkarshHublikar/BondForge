package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class YieldToMaturitySolverTest {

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
    void recoversYieldFromPriceGeneratedAtKnownYield() {
        BigDecimal knownYield = new BigDecimal("0.10");

        BigDecimal generatedPrice = BondPricer.price(
                createBond(),
                LocalDate.of(2025, 1, 1),
                knownYield
        ).presentValue();

        BigDecimal calculatedYield = YieldToMaturitySolver.solve(
                createBond(),
                LocalDate.of(2025, 1, 1),
                generatedPrice
        );

        assertTrue(
                calculatedYield.subtract(knownYield).abs()
                        .compareTo(new BigDecimal("0.00000001")) < 0
        );
    }

    @Test
    void solvesYieldForParBond() {
        BigDecimal yield = YieldToMaturitySolver.solve(
                createBond(),
                LocalDate.of(2025, 1, 1),
                new BigDecimal("1000")
        );

        // Coupon rate is 8%; a par bond should have a yield close to 8%.
        assertTrue(
                yield.subtract(new BigDecimal("0.08")).abs()
                        .compareTo(new BigDecimal("0.0001")) < 0
        );
    }

    @Test
    void rejectsZeroMarketPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> YieldToMaturitySolver.solve(
                        createBond(),
                        LocalDate.of(2025, 1, 1),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void rejectsNegativeMarketPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> YieldToMaturitySolver.solve(
                        createBond(),
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("-100")
                )
        );
    }

    @Test
    void rejectsValuationDateAtMaturity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> YieldToMaturitySolver.solve(
                        createBond(),
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("1000")
                )
        );
    }
}