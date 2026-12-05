# Problem 1: High-Precision Bond Pricing Engine

**Candidate Full Name:** Nishkarsh Parshuram Hublikar
**Institution & Roll Identifier:** VIT-AP University | 23BCE8217
**GitHub Repository:** https://github.com/NishkarshHublikar/BondForge
**Target Commit Hash:** [INSERT FINAL FROZEN SHA BEFORE SUBMISSION]

## 1. Problem Definition

BondForge addresses Problem Statement 1 by providing a deterministic bond pricing engine for bond terms, market yields, coupon cash flows, day-count conventions, accrued interest, yield-to-maturity and price elasticity analysis.

## 2. Solution Approach with Use Case

A client registers or supplies bond terms, selects a valuation date and provides a market yield. BondForge validates the inputs, generates future cash flows and calculates valuation and risk metrics. Market quotes can also be stored and retrieved for market-driven pricing.

The implementation uses Java, Spring Boot and PostgreSQL. The REST interface separates clients from the calculation engine. Stateless calculation methods support concurrent requests. The trade-off is a focused REST backend rather than a graphical trading terminal.

## 3. UI Design

No graphical user interface is included. The system exposes JSON REST endpoints that can be consumed by web, desktop or other client applications. API examples and execution instructions are provided in the README.

## 4. System Architecture & Technical Approach

The code is separated into model, engine, API and persistence layers. The engine implements ACT/360, ACT/365 Fixed, 30/360 US and ACT/ACT ISDA day-count calculations; maturity-anchored coupon schedules; regular and irregular first coupon cash flows; present-value pricing; accrued and clean/dirty price calculations; bisection-based YTM; Macaulay and modified duration; convexity; and midpoint price elasticity.

BigDecimal is used for monetary calculations and controlled rounding. PostgreSQL stores bond and market quote records. Spring Boot exposes validated REST endpoints. Docker Compose runs the application with PostgreSQL.

## 5. Invariants, Concurrency & Edge Conditions

Input validation rejects invalid bond terms and unsupported coupon frequencies. Cash flows are ordered by payment date, principal is repaid at maturity, and pricing calculations use no shared mutable state. Tests cover calculation behavior, API and persistence integration, and concurrent pricing requests.

Known limitations include configurable long/short stub rules, business-day calendars and adjustments, ex-coupon handling, market-quote staleness limits, and non-conventional cash-flow YTM cases.

## 6. Empirical Benchmarks & Performance Metrics

A local single-thread microbenchmark used 2,000 warm-up operations and 10,000 measured pricing operations. One recorded run achieved approximately 57,688 operations/second, with p50 13.2 microseconds, p95 24.8 microseconds and p99 55.9 microseconds. These are machine-specific observations, not production capacity guarantees or formal JMH results. A concurrency test exercised 1,000 pricing operations across eight threads.

## 7. Trade-Off Analysis & Scalability Limits

At 10x request volume, likely bottlenecks include database connection capacity, concurrent database reads/writes, request-level object allocation and CPU cost from repeated numerical calculations. Potential mitigations include connection-pool tuning, database indexing, caching immutable bond terms and eligible market quotes, profiling hot paths, and horizontal application scaling. These are proposed mitigations, not claimed benchmark results.

## 8. AI Assistance Audit Log

ChatGPT was used to discuss architecture, financial calculation approaches, debugging, test design and documentation. The developer reviewed changes and used local builds, automated tests and API checks for verification.

One AI-assisted test suggestion calculated an irregular first coupon using a direct day-count expression. Its expected value did not account for the engine's year-fraction rounding precision. The discrepancy was diagnosed and the test expectation was aligned with the implemented day-count calculation. AI suggestions were treated as proposals and verified through execution.
