
package com.bondforge.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class PriceElasticityCalculator {

    private static final int SCALE = 16;

    private PriceElasticityCalculator() {
    }

    public static PriceElasticityResult calculate(
            BigDecimal price1,
            BigDecimal quantity1,
            BigDecimal price2,
            BigDecimal quantity2
    ) {
        Objects.requireNonNull(price1, "First price is required");
        Objects.requireNonNull(quantity1, "First quantity is required");
        Objects.requireNonNull(price2, "Second price is required");
        Objects.requireNonNull(quantity2, "Second quantity is required");

        if (price1.signum() <= 0 || price2.signum() <= 0) {
            throw new IllegalArgumentException("Prices must be positive");
        }

        if (quantity1.signum() < 0 || quantity2.signum() < 0) {
            throw new IllegalArgumentException(
                    "Demand quantities cannot be negative"
            );
        }

        if (price1.compareTo(price2) == 0) {
            throw new IllegalArgumentException(
                    "Prices must be different"
            );
        }

        BigDecimal averageQuantity = quantity1.add(quantity2)
                .divide(BigDecimal.valueOf(2), SCALE, RoundingMode.HALF_EVEN);

        if (averageQuantity.signum() == 0) {
            throw new IllegalArgumentException(
                    "Elasticity is undefined when both quantities are zero"
            );
        }

        BigDecimal averagePrice = price1.add(price2)
                .divide(BigDecimal.valueOf(2), SCALE, RoundingMode.HALF_EVEN);

        BigDecimal percentageChangeInQuantity =
                quantity2.subtract(quantity1)
                        .divide(averageQuantity, SCALE, RoundingMode.HALF_EVEN);

        BigDecimal percentageChangeInPrice =
                price2.subtract(price1)
                        .divide(averagePrice, SCALE, RoundingMode.HALF_EVEN);

        BigDecimal elasticity = percentageChangeInQuantity.divide(
                percentageChangeInPrice,
                SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal absoluteElasticity = elasticity.abs();

        String classification;

        int comparison = absoluteElasticity.compareTo(BigDecimal.ONE);

        if (comparison > 0) {
            classification = "ELASTIC";
        } else if (comparison < 0) {
            classification = "INELASTIC";
        } else {
            classification = "UNIT_ELASTIC";
        }

        return new PriceElasticityResult(
                elasticity,
                absoluteElasticity,
                classification
        );
    }
}
