# Problem 1: High-Precision Bond Pricing Engine

**Candidate Full Name:** Nishkarsh Parshuram Hublikar
**Institution & Roll Identifier:** VIT-AP University | 23BCE8217
**GitHub Repository:** https://github.com/NishkarshHublikar/BondForge
**Target Commit Hash:** Implementation freeze: 3fa985f (final submission SHA recorded separately after the final commit).

## 1. Problem Definition

BondForge addresses Problem Statement 1 with a deterministic bond pricing engine supporting bond terms, market data, coupon cash flows, day-count conventions, accrued interest, yield-to-maturity, risk metrics and price elasticity.

## 2. Solution Approach with Use Case

A client registers bond terms and supplies a valuation date and market yield. BondForge validates inputs, generates future cash flows and calculates present value and risk metrics. Historical market quotes can be stored and retrieved for market-driven pricing. A sample evaluation script exercises registration, market-data submission, pricing and elasticity through the REST API.

## 3. UI Design

No graphical user interface is included. The system exposes JSON REST endpoints for web, desktop or other clients. The README provides API examples and a one-command sample evaluation.

## 4. System Architecture & Technical Approach

The model, engine, API and persistence layers separate domain terms, calculations, HTTP interfaces and storage. The engine implements ACT/360, ACT/365 Fixed, 30/360 US and ACT/ACT ISDA; maturity-anchored coupon schedules; regular and irregular first coupon cash flows; present-value pricing; accrued and clean/dirty price calculations; bisection-based YTM; Macaulay and modified duration; convexity; and midpoint price elasticity. Business-day payment-date adjustments support weekends, configured holidays, UNADJUSTED, FOLLOWING, MODIFIED_FOLLOWING and PRECEDING. Accrual boundaries remain unadjusted. BigDecimal is used for monetary calculations. PostgreSQL stores bonds and market quotes; Spring Boot exposes validated REST endpoints.

## 5. Invariants, Concurrency & Edge Conditions

Validation rejects invalid bond terms and unsupported coupon frequencies. Cash flows are ordered by payment date, principal is repaid at maturity, and pricing uses no shared mutable calculation state. Automated tests cover calculations, API/persistence integration and concurrent pricing. A concurrency test exercises 1,000 pricing operations across eight threads.

Limitations: configurable short/long stub execution, ex-coupon handling, and REST/database exposure of schedule convention settings are unsupported; API and persistence use default schedule conventions. Market quote staleness limits are not enforced. YTM does not guarantee a unique solution for non-conventional cash flows.

## 6. Empirical Benchmarks & Performance Metrics

The clean test run on December 6, 2026 completed with 77 tests, zero failures, zero errors and zero skipped; Maven reported BUILD SUCCESS. The local single-thread microbenchmark used 2,000 warm-up and 10,000 measured operations. Baseline bond: INR 1,000 face value, 8% semi-annual coupon, January 1, 2025 issue date, January 1, 2030 maturity, ACT_365_FIXED, 10% market yield and January 1, 2026 valuation date.

Environment: Windows 11 Home Single Language build 26300, Intel Core i5-13500H, 15.7 GB RAM, Java 24.0.2. Measured throughput was 61,429.17 operations/second; p50 13.8 microseconds, p95 26.9 microseconds and p99 55.1 microseconds. This is a machine-specific microbenchmark, not a production capacity guarantee or formal JMH result. The Docker sample evaluation completed in 57.26 seconds on the same host.

## 7. Trade-Off Analysis & Scalability Limits

At 10x request volume, likely bottlenecks include database connection capacity, concurrent database reads/writes, object allocation and CPU cost from numerical calculations. Potential mitigations include connection-pool tuning, indexing, caching immutable bond terms and eligible quotes, profiling and horizontal application scaling. These are proposed mitigations, not measured results.

## 8. AI Assistance Audit Log

ChatGPT was used for architecture discussions, financial calculation approaches, debugging, test design and documentation. Antigravity was used to verify repository implementation against the requirements and identify completed and incomplete items. No other AI assistants or coding utilities were used.

One AI-assisted test suggestion calculated an irregular first coupon using a direct day-count expression. Its expected value did not account for the engine's year-fraction rounding precision. The discrepancy was diagnosed and the test expectation aligned with the implemented day-count calculation. AI suggestions were reviewed and verified through local builds, automated tests and API checks.
