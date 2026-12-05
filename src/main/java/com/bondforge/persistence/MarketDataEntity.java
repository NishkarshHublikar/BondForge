package com.bondforge.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
    name = "market_data",
    indexes = {
        @Index(
            name = "idx_market_bond_date",
            columnList = "bond_id, valuation_date"
        )
    }
)
public class MarketDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bond_id", nullable = false, length = 100)
    private String bondId;

    @Column(name = "valuation_date", nullable = false)
    private LocalDate valuationDate;

    @Column(name = "annual_market_yield", nullable = false, precision = 12, scale = 8)
    private BigDecimal annualMarketYield;

    @Column(name = "source", nullable = false, length = 100)
    private String source;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    protected MarketDataEntity() {
    }

    public MarketDataEntity(
            String bondId,
            LocalDate valuationDate,
            BigDecimal annualMarketYield,
            String source
    ) {
        this.bondId = bondId;
        this.valuationDate = valuationDate;
        this.annualMarketYield = annualMarketYield;
        this.source = source;
        this.recordedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getBondId() {
        return bondId;
    }

    public LocalDate getValuationDate() {
        return valuationDate;
    }

    public BigDecimal getAnnualMarketYield() {
        return annualMarketYield;
    }

    public String getSource() {
        return source;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}