package com.bondforge.engine;

import java.math.BigDecimal;
import java.util.Objects;

public record BondPrice(
        BigDecimal presentValue,
        String currency,
        int cashFlowCount
) {
    public BondPrice {
        Objects.requireNonNull(presentValue, "Present value is required");
        Objects.requireNonNull(currency, "Currency is required");

        if (presentValue.signum() < 0) {
            throw new IllegalArgumentException("Present value cannot be negative");
        }

        if (cashFlowCount < 0) {
            throw new IllegalArgumentException("Cash flow count cannot be negative");
        }
    }
}