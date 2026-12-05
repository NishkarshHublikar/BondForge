
package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class BondPricer {

    private static final int SCALE = 16;

    private BondPricer() {
    }

    public static BondPrice price(
            BondTerms bond,
            LocalDate valuationDate,
            BigDecimal annualMarketYield
    ) {
        Objects.requireNonNull(bond, "Bond terms are required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(annualMarketYield, "Market yield is required");

        if (valuationDate.isBefore(bond.issueDate())
                || valuationDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be between issue date and maturity date"
            );
        }

        int frequency = bond.couponFrequency();

        BigDecimal periodicYield = annualMarketYield.divide(
                BigDecimal.valueOf(frequency),
                SCALE,
                RoundingMode.HALF_EVEN
        );

        if (periodicYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield must be greater than negative coupon frequency"
            );
        }

        List<CashFlow> cashFlows = CashFlowGenerator.generate(bond);

        BigDecimal presentValue = BigDecimal.ZERO;
        int discountedCount = 0;

        for (CashFlow cashFlow : cashFlows) {
            LocalDate paymentDate = cashFlow.paymentDate();

            if (!paymentDate.isAfter(valuationDate)) {
                continue;
            }

            BigDecimal timeInYears = DayCountCalculator.yearFraction(
                    valuationDate,
                    paymentDate,
                    bond.dayCountConvention()
            );

            double exponent = timeInYears.doubleValue() * frequency;
            double base = 1.0 + periodicYield.doubleValue();
            double discountFactor = Math.pow(base, -exponent);

            if (!Double.isFinite(discountFactor) || discountFactor < 0) {
                throw new ArithmeticException("Invalid discount factor");
            }

            BigDecimal discountedCashFlow = cashFlow.totalAmount()
                    .multiply(BigDecimal.valueOf(discountFactor));

            presentValue = presentValue.add(discountedCashFlow);
            discountedCount++;
        }

        return new BondPrice(
                presentValue.setScale(8, RoundingMode.HALF_EVEN),
                bond.currency(),
                discountedCount
        );
    }

    // NEW METHOD: Clean price, dirty price and accrued interest
    public static BondPricingResult priceWithAccruedInterest(
            BondTerms bond,
            LocalDate valuationDate,
            BigDecimal annualMarketYield
    ) {
        BondPrice dirtyPrice = price(
                bond,
                valuationDate,
                annualMarketYield
        );

        BigDecimal accruedInterest =
                AccruedInterestCalculator.calculate(bond, valuationDate);

        BigDecimal accruedRounded = accruedInterest.setScale(
                8, RoundingMode.HALF_EVEN
        );

        BigDecimal cleanPrice = dirtyPrice.presentValue()
                .subtract(accruedRounded)
                .setScale(8, RoundingMode.HALF_EVEN);

        return new BondPricingResult(
                dirtyPrice.presentValue(),
                accruedRounded,
                cleanPrice,
                dirtyPrice.currency(),
                dirtyPrice.cashFlowCount()
        );
    }
}
