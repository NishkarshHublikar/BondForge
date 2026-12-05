
package com.bondforge.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceElasticityCalculatorTest {

    @Test
    void calculatesElasticDemandUsingMidpointMethod() {
        PriceElasticityResult result =
                PriceElasticityCalculator.calculate(
                        new BigDecimal("980"),
                        new BigDecimal("10000"),
                        new BigDecimal("1000"),
                        new BigDecimal("8000")
                );

        assertEquals(
                0,
                new BigDecimal("-11.0000000000000000")
                        .compareTo(result.elasticity())
        );

        assertEquals("ELASTIC", result.classification());
    }

    @Test
    void classifiesInelasticDemand() {
        PriceElasticityResult result =
                PriceElasticityCalculator.calculate(
                        new BigDecimal("100"),
                        new BigDecimal("1000"),
                        new BigDecimal("110"),
                        new BigDecimal("950")
                );

        assertEquals("INELASTIC", result.classification());
    }

    @Test
    void classifiesUnitElasticDemand() {
        PriceElasticityResult result =
                PriceElasticityCalculator.calculate(
                        new BigDecimal("100"),
                        new BigDecimal("100"),
                        new BigDecimal("200"),
                        new BigDecimal("50")
                );

        assertEquals("UNIT_ELASTIC", result.classification());
    }

    @Test
    void rejectsEqualPrices() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PriceElasticityCalculator.calculate(
                        new BigDecimal("100"),
                        new BigDecimal("100"),
                        new BigDecimal("100"),
                        new BigDecimal("80")
                )
        );
    }

    @Test
    void rejectsNegativeDemand() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PriceElasticityCalculator.calculate(
                        new BigDecimal("100"),
                        new BigDecimal("-10"),
                        new BigDecimal("110"),
                        new BigDecimal("80")
                )
        );
    }

    @Test
    void rejectsZeroDemandAtBothObservations() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PriceElasticityCalculator.calculate(
                        new BigDecimal("100"),
                        BigDecimal.ZERO,
                        new BigDecimal("110"),
                        BigDecimal.ZERO
                )
        );
    }
}
