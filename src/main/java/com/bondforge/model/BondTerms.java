package com.bondforge.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record BondTerms(

        String bondId,

        BigDecimal faceValue,

        BigDecimal annualCouponRate,

        LocalDate issueDate,

        LocalDate maturityDate,

        int couponFrequency,

        DayCountConvention dayCountConvention,

        String currency

) {

    public BondTerms {

        Objects.requireNonNull(bondId, "Bond ID is required");
        Objects.requireNonNull(faceValue, "Face value is required");
        Objects.requireNonNull(annualCouponRate, "Coupon rate is required");
        Objects.requireNonNull(issueDate, "Issue date is required");
        Objects.requireNonNull(maturityDate, "Maturity date is required");
        Objects.requireNonNull(
                dayCountConvention,
                "Day count convention is required"
        );

        if (bondId.isBlank()) {
            throw new IllegalArgumentException(
                    "Bond ID cannot be blank"
            );
        }

        if (faceValue.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Face value must be positive"
            );
        }

        if (annualCouponRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Coupon rate cannot be negative"
            );
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity must be after issue date"
            );
        }

        if (couponFrequency != 1 &&
            couponFrequency != 2 &&
            couponFrequency != 4 &&
            couponFrequency != 12) {

            throw new IllegalArgumentException(
                    "Frequency must be 1, 2, 4 or 12"
            );
        }

        if (currency == null ||
            !currency.matches("[A-Z]{3}")) {

            throw new IllegalArgumentException(
                    "Currency must be a three-letter uppercase code"
            );
        }
    }
}