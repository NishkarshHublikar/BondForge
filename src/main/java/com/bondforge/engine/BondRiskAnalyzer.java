package com.bondforge.engine;

import com.bondforge.model.BondTerms;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class BondRiskAnalyzer {

    private static final int SCALE = 12;
    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_EVEN);

    private BondRiskAnalyzer() {
    }

    public static BondRiskMetrics analyze(
            BondTerms bond,
            LocalDate valuationDate,
            BigDecimal annualMarketYield
    ) {
        Objects.requireNonNull(bond, "Bond terms are required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(annualMarketYield, "Market yield is required");

        int frequency = bond.couponFrequency();

        BigDecimal periodicYield = annualMarketYield.divide(
                BigDecimal.valueOf(frequency), SCALE, RoundingMode.HALF_EVEN
        );

        if (periodicYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield must be greater than negative coupon frequency"
            );
        }

        if (valuationDate.isBefore(bond.issueDate())
                || valuationDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException("Invalid valuation date");
        }

        List<CashFlow> cashFlows = CashFlowGenerator.generate(bond);

        BigDecimal presentValue = BigDecimal.ZERO;
        BigDecimal weightedTime = BigDecimal.ZERO;
        BigDecimal convexityNumerator = BigDecimal.ZERO;

        BigDecimal base = BigDecimal.ONE.add(periodicYield);

        for (CashFlow cashFlow : cashFlows) {
            if (!cashFlow.paymentDate().isAfter(valuationDate)) {
                continue;
            }

            BigDecimal time = DayCountCalculator.yearFraction(
                    valuationDate,
                    cashFlow.paymentDate(),
                    bond.dayCountConvention()
            );

            BigDecimal exponent = time.multiply(BigDecimal.valueOf(frequency));
            double discountFactor = Math.pow(
                    base.doubleValue(),
                    -exponent.doubleValue()
            );

            if (!Double.isFinite(discountFactor) || discountFactor < 0) {
                throw new ArithmeticException("Invalid discount factor");
            }

            BigDecimal discountedAmount = cashFlow.totalAmount()
                    .multiply(BigDecimal.valueOf(discountFactor), MC);

            presentValue = presentValue.add(discountedAmount, MC);

            weightedTime = weightedTime.add(
                    discountedAmount.multiply(time, MC), MC
            );

            BigDecimal convexityFactor = exponent
                    .multiply(exponent.add(BigDecimal.ONE), MC)
                    .divide(
                            BigDecimal.valueOf(frequency * (long) frequency)
                                    .multiply(base.multiply(base, MC), MC),
                            MC
                    );

            convexityNumerator = convexityNumerator.add(
                    discountedAmount.multiply(convexityFactor, MC), MC
            );
        }

        if (presentValue.signum() == 0) {
            throw new IllegalArgumentException(
                    "No future cash flows remain on the valuation date"
            );
        }

        BigDecimal macaulayDuration = weightedTime.divide(presentValue, MC);

        BigDecimal modifiedDuration = macaulayDuration.divide(base, MC);

        BigDecimal convexity = convexityNumerator.divide(presentValue, MC);

        return new BondRiskMetrics(
                macaulayDuration.setScale(SCALE, RoundingMode.HALF_EVEN),
                modifiedDuration.setScale(SCALE, RoundingMode.HALF_EVEN),
                convexity.setScale(SCALE, RoundingMode.HALF_EVEN),
                presentValue.setScale(8, RoundingMode.HALF_EVEN)
        );
    }
}