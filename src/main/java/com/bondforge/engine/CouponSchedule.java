package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CouponSchedule {

    private CouponSchedule() {}

    public static List<LocalDate> generate(BondTerms bond) {

        int monthsBetweenPayments = 12 / bond.couponFrequency();

        List<LocalDate> dates = new ArrayList<>();

        LocalDate maturity = bond.maturityDate();

        LocalDate paymentDate = maturity;

        while (paymentDate.isAfter(bond.issueDate())) {

            dates.add(paymentDate);

            paymentDate = maturity.minusMonths(
                    (long) dates.size() * monthsBetweenPayments
            );
        }

        Collections.reverse(dates);

        return Collections.unmodifiableList(dates);
    }
}