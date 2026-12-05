package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.ScheduleConventions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class CouponSchedule {

    private CouponSchedule() {
    }

    /**
     * Returns the original, unadjusted coupon dates.
     * These dates remain the basis for accrued-interest calculations.
     */
    public static List<LocalDate> generate(BondTerms bond) {
        Objects.requireNonNull(bond, "Bond terms are required");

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

    /**
     * Builds coupon periods with unadjusted accrual dates and
     * convention-adjusted payment dates.
     */
    public static List<CouponPeriod> generatePeriods(BondTerms bond) {
        Objects.requireNonNull(bond, "Bond terms are required");

        List<LocalDate> unadjustedDates = generate(bond);
        ScheduleConventions conventions = bond.scheduleConventions();

        List<CouponPeriod> periods = new ArrayList<>();
        LocalDate accrualStart = bond.issueDate();
        LocalDate previousPaymentDate = null;

        for (LocalDate accrualEnd : unadjustedDates) {
            LocalDate adjustedPaymentDate =
                    BusinessDayCalendar.adjust(accrualEnd, conventions);

            if (previousPaymentDate != null
                    && !adjustedPaymentDate.isAfter(previousPaymentDate)) {
                throw new IllegalArgumentException(
                        "Business-day adjustment produced non-increasing payment dates"
                );
            }

            periods.add(new CouponPeriod(
                    accrualStart,
                    accrualEnd,
                    adjustedPaymentDate
            ));

            accrualStart = accrualEnd;
            previousPaymentDate = adjustedPaymentDate;
        }

        return List.copyOf(periods);
    }
}
