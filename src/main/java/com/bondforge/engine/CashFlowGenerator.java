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

        BigDecimal couponAmount = bond.faceValue()
                .multiply(bond.annualCouponRate())
                .divide(
                        BigDecimal.valueOf(bond.couponFrequency()),
                        SCALE,
                        RoundingMode.HALF_EVEN
                );

        for (LocalDate paymentDate : paymentDates) {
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