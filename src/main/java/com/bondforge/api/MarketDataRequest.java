package com.bondforge.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MarketDataRequest(
        @NotNull LocalDate valuationDate,
        @NotNull BigDecimal annualMarketYield,
        @NotBlank String source
) {
}