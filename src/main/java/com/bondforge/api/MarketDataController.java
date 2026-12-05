package com.bondforge.api;

import com.bondforge.engine.*;
import com.bondforge.model.BondTerms;
import com.bondforge.persistence.BondService;
import com.bondforge.persistence.MarketDataEntity;
import com.bondforge.persistence.MarketDataService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/bonds/{bondId}")
public class MarketDataController {

    private final MarketDataService marketDataService;
    private final BondService bondService;

    public MarketDataController(
            MarketDataService marketDataService,
            BondService bondService
    ) {
        this.marketDataService = marketDataService;
        this.bondService = bondService;
    }

    @PostMapping("/market-data")
    public MarketDataResponse saveMarketData(
            @PathVariable String bondId,
            @Valid @RequestBody MarketDataRequest request
    ) {
        MarketDataEntity saved = marketDataService.saveMarketData(
                bondId,
                request.valuationDate(),
                request.annualMarketYield(),
                request.source()
        );

        return toResponse(saved);
    }

    @GetMapping("/market-data/latest")
    public MarketDataResponse getLatestMarketData(
            @PathVariable String bondId,
            @RequestParam LocalDate valuationDate
    ) {
        return toResponse(
                marketDataService.getLatestMarketData(bondId, valuationDate)
        );
    }

    @PostMapping("/price-from-market")
    public BondPricingResponse priceFromMarket(
            @PathVariable String bondId,
            @RequestParam LocalDate valuationDate
    ) {
        BondTerms bond = bondService.getBond(bondId);

        MarketDataEntity marketData = marketDataService.getLatestMarketData(
                bondId,
                valuationDate
        );

        var yield = marketData.getAnnualMarketYield();

        return new BondPricingResponse(
                BondPricer.price(bond, valuationDate, yield),
                BondRiskAnalyzer.analyze(bond, valuationDate, yield),
                CashFlowGenerator.generate(bond).stream()
                        .filter(flow -> flow.paymentDate().isAfter(valuationDate))
                        .toList()
        );
    }

    private MarketDataResponse toResponse(MarketDataEntity entity) {
        return new MarketDataResponse(
                entity.getId(),
                entity.getBondId(),
                entity.getValuationDate(),
                entity.getAnnualMarketYield(),
                entity.getSource(),
                entity.getRecordedAt()
        );
    }

    public record MarketDataResponse(
            Long id,
            String bondId,
            LocalDate valuationDate,
            java.math.BigDecimal annualMarketYield,
            String source,
            java.time.Instant recordedAt
    ) {
    }
}