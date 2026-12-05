package com.bondforge.api;

import com.bondforge.engine.BondPricingResult;
import com.bondforge.engine.BondRiskMetrics;
import com.bondforge.engine.CashFlow;

import java.util.List;

public record BondPricingWithAccruedInterestResponse(
        BondPricingResult pricing,
        BondRiskMetrics riskMetrics,
        List<CashFlow> cashFlows
) {
    public BondPricingWithAccruedInterestResponse {
        cashFlows = List.copyOf(cashFlows);
    }
}