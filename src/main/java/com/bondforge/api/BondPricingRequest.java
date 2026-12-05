package com.bondforge.api;

import com.bondforge.model.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondPricingRequest(
        @NotBlank String bondId,
        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal faceValue,
        @NotNull @DecimalMin("0.0")
        BigDecimal annualCouponRate,
        @NotNull LocalDate issueDate,
        @NotNull LocalDate maturityDate,
        @Positive int couponFrequency,
        @NotNull DayCountConvention dayCountConvention,
        @NotBlank String currency,
        @NotNull LocalDate valuationDate,
        @NotNull BigDecimal annualMarketYield
) {
}