package com.bondforge.persistence;

import com.bondforge.model.BondTerms;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class MarketDataService {

    private final MarketDataRepository marketDataRepository;
    private final BondService bondService;

    public MarketDataService(
            MarketDataRepository marketDataRepository,
            BondService bondService
    ) {
        this.marketDataRepository = marketDataRepository;
        this.bondService = bondService;
    }

    @Transactional
    public MarketDataEntity saveMarketData(
            String bondId,
            LocalDate valuationDate,
            BigDecimal annualMarketYield,
            String source
    ) {
        BondTerms bond = bondService.getBond(bondId);

        if (valuationDate.isBefore(bond.issueDate())
                || valuationDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Market data date must be within the bond's lifetime"
            );
        }

        BigDecimal minimumYield = BigDecimal.valueOf(
                -bond.couponFrequency()
        );

        if (annualMarketYield.compareTo(minimumYield) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield must be greater than negative coupon frequency"
            );
        }

        MarketDataEntity entity = new MarketDataEntity(
                bondId,
                valuationDate,
                annualMarketYield,
                source
        );

        return marketDataRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public MarketDataEntity getLatestMarketData(
            String bondId,
            LocalDate valuationDate
    ) {
        bondService.getBond(bondId);

        return marketDataRepository
                .findFirstByBondIdAndValuationDateLessThanEqualOrderByValuationDateDescRecordedAtDesc(
                        bondId,
                        valuationDate
                )
                .orElseThrow(() -> new MarketDataNotFoundException(
                        "No market data available for bond " + bondId
                                + " on or before " + valuationDate
                ));
    }
}