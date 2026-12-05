package com.bondforge.api;

import com.bondforge.engine.BondPrice;
import com.bondforge.engine.BondRiskMetrics;
import com.bondforge.engine.CashFlow;

import java.util.List;

public record BondPricingResponse(
        BondPrice price,
        BondRiskMetrics riskMetrics,
        List<CashFlow> cashFlows
) {
    public BondPricingResponse {
        cashFlows = List.copyOf(cashFlows);
    }
}