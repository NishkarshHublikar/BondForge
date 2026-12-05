package com.bondforge.engine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record CashFlow(
        LocalDate paymentDate,
        BigDecimal couponAmount,
        BigDecimal principalAmount,
        BigDecimal totalAmount
) {
    public CashFlow {
        Objects.requireNonNull(paymentDate, "Payment date is required");
        Objects.requireNonNull(couponAmount, "Coupon amount is required");
        Objects.requireNonNull(principalAmount, "Principal amount is required");
        Objects.requireNonNull(totalAmount, "Total amount is required");

        if (couponAmount.signum() < 0 || principalAmount.signum() < 0) {
            throw new IllegalArgumentException("Cash flow amounts cannot be negative");
        }

        if (couponAmount.add(principalAmount).compareTo(totalAmount) != 0) {
            throw new IllegalArgumentException("Total must equal coupon plus principal");
        }
    }
}