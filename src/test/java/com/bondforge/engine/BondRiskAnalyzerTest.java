package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondRiskAnalyzerTest {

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
    void calculatesPositiveDurationAndConvexity() {
        BondRiskMetrics metrics = BondRiskAnalyzer.analyze(
                createBond(),
                LocalDate.of(2025, 1, 1),
                new BigDecimal("0.10")
        );

        assertTrue(metrics.macaulayDuration().signum() > 0);
        assertTrue(metrics.modifiedDuration().signum() > 0);
        assertTrue(metrics.convexity().signum() > 0);
    }

    @Test
    void modifiedDurationIsLessThanMacaulayDurationForPositiveYield() {
        BondRiskMetrics metrics = BondRiskAnalyzer.analyze(
                createBond(),
                LocalDate.of(2025, 1, 1),
                new BigDecimal("0.10")
        );

        assertTrue(
                metrics.modifiedDuration()
                        .compareTo(metrics.macaulayDuration()) < 0
        );
    }

    @Test
    void riskMetricsUseSamePresentValueAsPricer() {
        LocalDate valuationDate = LocalDate.of(2025, 1, 1);
        BigDecimal yield = new BigDecimal("0.10");

        BondPrice price = BondPricer.price(createBond(), valuationDate, yield);
        BondRiskMetrics metrics = BondRiskAnalyzer.analyze(
                createBond(), valuationDate, yield
        );

        assertEquals(
                0,
                price.presentValue().compareTo(metrics.presentValue())
        );
    }

    @Test
    void rejectsValuationAtMaturityWhenNoCashFlowsRemain() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BondRiskAnalyzer.analyze(
                        createBond(),
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void rejectsInvalidYield() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BondRiskAnalyzer.analyze(
                        createBond(),
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("-2.0")
                )
        );
    }
}