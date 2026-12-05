package com.bondforge.engine;

import java.time.LocalDate;
import java.util.Objects;

public record CouponPeriod(
        LocalDate accrualStartDate,
        LocalDate accrualEndDate,
        LocalDate paymentDate
) {
    public CouponPeriod {
        Objects.requireNonNull(accrualStartDate, "Accrual start date is required");
        Objects.requireNonNull(accrualEndDate, "Accrual end date is required");
        Objects.requireNonNull(paymentDate, "Payment date is required");

        if (!accrualEndDate.isAfter(accrualStartDate)) {
            throw new IllegalArgumentException(
                    "Accrual end date must be after accrual start date"
            );
        }
    }
}
