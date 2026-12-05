package com.bondforge.engine;

import java.math.BigDecimal;
import java.util.Objects;

public record BondPricingResult(
        BigDecimal dirtyPrice,
        BigDecimal accruedInterest,
        BigDecimal cleanPrice,
        String currency,
        int cashFlowCount
) {
    public BondPricingResult {
        Objects.requireNonNull(dirtyPrice, "Dirty price is required");
        Objects.requireNonNull(accruedInterest, "Accrued interest is required");
        Objects.requireNonNull(cleanPrice, "Clean price is required");
        Objects.requireNonNull(currency, "Currency is required");

        if (dirtyPrice.signum() < 0 || accruedInterest.signum() < 0
                || cleanPrice.signum() < 0) {
            throw new IllegalArgumentException("Prices cannot be negative");
        }

        if (cashFlowCount < 0) {
            throw new IllegalArgumentException("Cash flow count cannot be negative");
        }

        if (dirtyPrice.subtract(accruedInterest).compareTo(cleanPrice) != 0) {
            throw new IllegalArgumentException(
                    "Clean price must equal dirty price minus accrued interest"
            );
        }
    }
}