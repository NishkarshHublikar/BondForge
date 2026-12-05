package com.bondforge.api;

import com.bondforge.engine.*;
import com.bondforge.model.BondTerms;
import com.bondforge.persistence.BondService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondController {

    private final BondService bondService;

    public BondController(BondService bondService) {
        this.bondService = bondService;
    }

    @PostMapping
    public BondTerms createBond(
            @Valid @RequestBody BondRegistrationRequest request
    ) {
        return bondService.createBond(toBondTerms(
                request.bondId(),
                request.faceValue(),
                request.annualCouponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.currency()
        ));
    }

    @GetMapping("/{bondId}")
    public BondTerms getBond(@PathVariable String bondId) {
        return bondService.getBond(bondId);
    }

    @GetMapping
    public List<BondTerms> getAllBonds() {
        return bondService.getAllBonds();
    }

    @PostMapping("/price")
    public BondPricingResponse priceBond(
            @Valid @RequestBody BondPricingRequest request
    ) {
        BondTerms bond = toBondTerms(
                request.bondId(),
                request.faceValue(),
                request.annualCouponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.currency()
        );

        BondPrice price = BondPricer.price(
                bond,
                request.valuationDate(),
                request.annualMarketYield()
        );

        BondRiskMetrics riskMetrics = BondRiskAnalyzer.analyze(
                bond,
                request.valuationDate(),
                request.annualMarketYield()
        );

        return new BondPricingResponse(
                price,
                riskMetrics,
                CashFlowGenerator.generate(bond).stream()
                        .filter(flow -> flow.paymentDate()
                                .isAfter(request.valuationDate()))
                        .toList()
        );
    }

        @PostMapping("/price-with-accrued-interest")
    public BondPricingWithAccruedInterestResponse priceBondWithAccruedInterest(
            @Valid @RequestBody BondPricingRequest request
    ) {
        BondTerms bond = toBondTerms(
                request.bondId(),
                request.faceValue(),
                request.annualCouponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.currency()
        );

        BondPricingResult pricing = BondPricer.priceWithAccruedInterest(
                bond,
                request.valuationDate(),
                request.annualMarketYield()
        );

        BondRiskMetrics riskMetrics = BondRiskAnalyzer.analyze(
                bond,
                request.valuationDate(),
                request.annualMarketYield()
        );

        List<CashFlow> futureCashFlows = CashFlowGenerator.generate(bond)
                .stream()
                .filter(flow -> flow.paymentDate()
                        .isAfter(request.valuationDate()))
                .toList();

        return new BondPricingWithAccruedInterestResponse(
                pricing,
                riskMetrics,
                futureCashFlows
        );
    }

    @PostMapping("/ytm")
    public YtmResponse calculateYtm(
            @Valid @RequestBody BondYtmRequest request
    ) {
        BondTerms bond = toBondTerms(
                request.bondId(),
                request.faceValue(),
                request.annualCouponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention(),
                request.currency()
        );

        BigDecimal yield = YieldToMaturitySolver.solve(
                bond,
                request.valuationDate(),
                request.marketPrice()
        );

        return new YtmResponse(request.marketPrice(), yield);
    }
    
    @PostMapping("/elasticity")
    public PriceElasticityResponse calculatePriceElasticity(
            @Valid @RequestBody PriceElasticityRequest request
    ) {
        PriceElasticityResult result =
                PriceElasticityCalculator.calculate(
                        request.price1(),
                        request.quantity1(),
                        request.price2(),
                        request.quantity2()
                );

        return PriceElasticityResponse.from(result);
    }

    private BondTerms toBondTerms(
            String bondId,
            BigDecimal faceValue,
            BigDecimal couponRate,
            LocalDate issueDate,
            LocalDate maturityDate,
            int frequency,
            com.bondforge.model.DayCountConvention convention,
            String currency
    ) {
        return new BondTerms(
                bondId,
                faceValue,
                couponRate,
                issueDate,
                maturityDate,
                frequency,
                convention,
                currency
        );
    }

    public record YtmResponse(
            BigDecimal marketPrice,
            BigDecimal annualYield
    ) {
    }
}