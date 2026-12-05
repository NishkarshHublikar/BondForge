package com.bondforge.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface MarketDataRepository
        extends JpaRepository<MarketDataEntity, Long> {

    Optional<MarketDataEntity>
    findFirstByBondIdAndValuationDateLessThanEqualOrderByValuationDateDescRecordedAtDesc(
            String bondId,
            LocalDate valuationDate
    );
}