package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class AccruedInterestCalculator {

    private static final int SCALE = 12;

    private AccruedInterestCalculator() {
    }

    public static BigDecimal calculate(
            BondTerms bond,
            LocalDate valuationDate
    ) {
        Objects.requireNonNull(bond, "Bond terms are required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");

        if (valuationDate.isBefore(bond.issueDate())
                || valuationDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be between issue date and maturity date"
            );
        }

        if (valuationDate.equals(bond.issueDate())
                || valuationDate.equals(bond.maturityDate())) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_EVEN);
        }

        List<LocalDate> couponDates = CouponSchedule.generate(bond);

        LocalDate previousCouponDate = bond.issueDate();
        LocalDate nextCouponDate = null;

        for (LocalDate couponDate : couponDates) {
            if (!couponDate.isAfter(valuationDate)) {
                previousCouponDate = couponDate;
            } else {
                nextCouponDate = couponDate;
                break;
            }
        }

        if (nextCouponDate == null) {
            return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_EVEN);
        }

        BigDecimal couponAmount = bond.faceValue()
                .multiply(bond.annualCouponRate())
                .divide(
                        BigDecimal.valueOf(bond.couponFrequency()),
                        SCALE,
                        RoundingMode.HALF_EVEN
                );

        BigDecimal elapsedFraction = DayCountCalculator.yearFraction(
                previousCouponDate,
                valuationDate,
                bond.dayCountConvention()
        );

        BigDecimal fullPeriodFraction = DayCountCalculator.yearFraction(
                previousCouponDate,
                nextCouponDate,
                bond.dayCountConvention()
        );

        if (fullPeriodFraction.signum() <= 0) {
            throw new ArithmeticException(
                    "Coupon period must have a positive day-count fraction"
            );
        }

        return couponAmount
                .multiply(elapsedFraction)
                .divide(fullPeriodFraction, SCALE, RoundingMode.HALF_EVEN)
                .setScale(SCALE, RoundingMode.HALF_EVEN);
    }
}