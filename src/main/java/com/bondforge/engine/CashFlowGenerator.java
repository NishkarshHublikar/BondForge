
package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CashFlowGenerator {

    private static final int SCALE = 12;

    private CashFlowGenerator() {
    }

    public static List<CashFlow> generate(BondTerms bond) {
        Objects.requireNonNull(bond, "Bond terms are required");

        List<LocalDate> paymentDates = CouponSchedule.generate(bond);
        List<CashFlow> cashFlows = new ArrayList<>();

        int monthsBetweenPayments = 12 / bond.couponFrequency();

        BigDecimal regularCoupon = bond.faceValue()
                .multiply(bond.annualCouponRate())
                .divide(
                        BigDecimal.valueOf(bond.couponFrequency()),
                        SCALE,
                        RoundingMode.HALF_EVEN
                );

        for (int i = 0; i < paymentDates.size(); i++) {
            LocalDate paymentDate = paymentDates.get(i);

            BigDecimal couponAmount = regularCoupon;

            // Adjust the first coupon if the initial period is irregular.
            if (i == 0 &&
                    !paymentDate.equals(
                            bond.issueDate().plusMonths(monthsBetweenPayments)
                    )) {

                BigDecimal yearFraction = DayCountCalculator.yearFraction(
                        bond.issueDate(),
                        paymentDate,
                        bond.dayCountConvention()
                );

                couponAmount = bond.faceValue()
                        .multiply(bond.annualCouponRate())
                        .multiply(yearFraction)
                        .setScale(SCALE, RoundingMode.HALF_EVEN);
            }

            boolean isMaturity = paymentDate.equals(bond.maturityDate());

            BigDecimal principal = isMaturity
                    ? bond.faceValue()
                    : BigDecimal.ZERO;

            BigDecimal total = couponAmount.add(principal);

            cashFlows.add(new CashFlow(
                    paymentDate,
                    couponAmount,
                    principal,
                    total
            ));
        }

        return List.copyOf(cashFlows);
    }
}
