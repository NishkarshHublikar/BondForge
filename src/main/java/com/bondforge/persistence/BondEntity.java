package com.bondforge.persistence;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bonds")
public class BondEntity {

    @Id
    @Column(name = "bond_id", nullable = false, length = 100)
    private String bondId;

    @Column(name = "face_value", nullable = false, precision = 19, scale = 6)
    private BigDecimal faceValue;

    @Column(name = "annual_coupon_rate", nullable = false, precision = 12, scale = 8)
    private BigDecimal annualCouponRate;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @Column(name = "coupon_frequency", nullable = false)
    private int couponFrequency;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_count_convention", nullable = false, length = 30)
    private DayCountConvention dayCountConvention;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    protected BondEntity() {
        // Required by JPA
    }

    public BondEntity(BondTerms terms) {
        this.bondId = terms.bondId();
        this.faceValue = terms.faceValue();
        this.annualCouponRate = terms.annualCouponRate();
        this.issueDate = terms.issueDate();
        this.maturityDate = terms.maturityDate();
        this.couponFrequency = terms.couponFrequency();
        this.dayCountConvention = terms.dayCountConvention();
        this.currency = terms.currency();
    }

    public BondTerms toBondTerms() {
        return new BondTerms(
                bondId,
                faceValue,
                annualCouponRate,
                issueDate,
                maturityDate,
                couponFrequency,
                dayCountConvention,
                currency
        );
    }

    public String getBondId() {
        return bondId;
    }

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public BigDecimal getAnnualCouponRate() {
        return annualCouponRate;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public int getCouponFrequency() {
        return couponFrequency;
    }

    public DayCountConvention getDayCountConvention() {
        return dayCountConvention;
    }

    public String getCurrency() {
        return currency;
    }
}