package com.bondforge.engine;

import java.math.BigDecimal;
import java.util.Objects;

public record BondRiskMetrics(
        BigDecimal macaulayDuration,
        BigDecimal modifiedDuration,
        BigDecimal convexity,
        BigDecimal presentValue
) {
    public BondRiskMetrics {
        Objects.requireNonNull(macaulayDuration);
        Objects.requireNonNull(modifiedDuration);
        Objects.requireNonNull(convexity);
        Objects.requireNonNull(presentValue);

        if (macaulayDuration.signum() < 0
                || modifiedDuration.signum() < 0
                || convexity.signum() < 0
                || presentValue.signum() < 0) {
            throw new IllegalArgumentException("Risk metrics cannot be negative");
        }
    }
}