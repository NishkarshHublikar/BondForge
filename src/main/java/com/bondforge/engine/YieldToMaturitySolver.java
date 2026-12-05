package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public final class YieldToMaturitySolver {

    private static final int MAX_ITERATIONS = 200;
    private static final int RESULT_SCALE = 12;
    private static final BigDecimal PRICE_TOLERANCE =
            new BigDecimal("0.00000001");
    private static final BigDecimal YIELD_TOLERANCE =
            new BigDecimal("0.000000000001");

    private YieldToMaturitySolver() {
    }

    public static BigDecimal solve(
            BondTerms bond,
            LocalDate valuationDate,
            BigDecimal marketPrice
    ) {
        Objects.requireNonNull(bond, "Bond terms are required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(marketPrice, "Market price is required");

        if (marketPrice.signum() <= 0) {
            throw new IllegalArgumentException("Market price must be positive");
        }

        if (!valuationDate.isBefore(bond.maturityDate())
                || valuationDate.isBefore(bond.issueDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be between issue date and maturity date"
            );
        }

        BigDecimal frequency = BigDecimal.valueOf(bond.couponFrequency());

        BigDecimal low = frequency.multiply(new BigDecimal("-0.99"));
        BigDecimal high = BigDecimal.ONE;

        BigDecimal lowPrice = priceAt(bond, valuationDate, low);
        BigDecimal highPrice = priceAt(bond, valuationDate, high);

        // Increase the upper yield until its model price is below market price.
        while (highPrice.compareTo(marketPrice) > 0) {
            high = high.multiply(BigDecimal.valueOf(2));

            if (high.compareTo(new BigDecimal("1000000")) > 0) {
                throw new ArithmeticException("Could not bracket the YTM");
            }

            highPrice = priceAt(bond, valuationDate, high);
        }

        if (lowPrice.compareTo(marketPrice) < 0) {
            throw new ArithmeticException("Could not bracket the YTM");
        }

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            BigDecimal mid = low.add(high)
                    .divide(BigDecimal.valueOf(2), RESULT_SCALE + 4,
                            RoundingMode.HALF_EVEN);

            BigDecimal calculatedPrice = priceAt(bond, valuationDate, mid);
            BigDecimal priceDifference =
                    calculatedPrice.subtract(marketPrice).abs();

            if (priceDifference.compareTo(PRICE_TOLERANCE) <= 0
                    || high.subtract(low).abs().compareTo(YIELD_TOLERANCE) <= 0) {
                return mid.setScale(RESULT_SCALE, RoundingMode.HALF_EVEN);
            }

            // Bond price decreases as yield increases for positive cash flows.
            if (calculatedPrice.compareTo(marketPrice) > 0) {
                low = mid;
            } else {
                high = mid;
            }
        }

        throw new ArithmeticException("YTM solver did not converge");
    }

    private static BigDecimal priceAt(
            BondTerms bond,
            LocalDate valuationDate,
            BigDecimal yield
    ) {
        return BondPricer.price(bond, valuationDate, yield).presentValue();
    }
}