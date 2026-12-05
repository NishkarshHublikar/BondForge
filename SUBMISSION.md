# BondForge — Engineering Submission

## 1. Overview

BondForge is a Java 21 and Spring Boot-based fixed-income bond pricing engine backed by PostgreSQL. It exposes REST APIs for bond registration, cash-flow generation, present-value pricing, accrued interest, yield-to-maturity calculation, risk analytics and market-data-driven valuation.

## 2. Engineering Design

The implementation separates responsibilities into four layers:

- **Model:** Immutable bond terms and supported day-count conventions.
- **Engine:** Coupon schedules, cash flows, pricing, accrued interest, YTM and risk calculations.
- **API:** Validated REST endpoints and structured responses.
- **Persistence:** PostgreSQL entities, repositories and services.

Pricing calculations use stateless methods. The YTM solver uses bisection with bounded iterations and numerical tolerances. Market-data retrieval selects the latest quote on or before the requested valuation date, using recording time to resolve same-date quotes.

## 3. Financial Functionality

Implemented functionality includes:

- ACT/360, ACT/365 Fixed, 30/360 US and ACT/ACT ISDA day-count conventions.
- Annual, semi-annual, quarterly and monthly coupon frequencies.
- Maturity-anchored coupon schedules and principal repayment at maturity.
- Present-value pricing using periodic yields and fractional discount periods.
- Dirty price, accrued interest and clean price.
- Macaulay duration, modified duration and convexity.
- Numerical yield-to-maturity calculation.
- Historical market-yield storage and market-based pricing.

## 4. Correctness and Verification

The latest clean Maven test run completed successfully:

- 54 tests executed.
- 0 failures, 0 errors and 0 skipped.
- Includes unit tests, REST/persistence integration tests, concurrency checks and a pricing microbenchmark.

A Docker-based end-to-end smoke test also verified application startup, PostgreSQL connectivity, bond registration and retrieval, direct pricing, clean/dirty pricing, YTM recovery, market-data persistence and market-based pricing.

A YTM round-trip test recovered an input yield of 9% as approximately 9.0000000001%.

## 5. Performance Evidence

A local single-thread microbenchmark used 2,000 warm-up operations and 10,000 measured pricing operations. One recorded run achieved:

- Throughput: approximately 57,688 operations/second.
- p50: 13.2 µs.
- p95: 24.8 µs.
- p99: 55.9 µs.

These figures are local microbenchmark observations, not production capacity guarantees or formal JMH results.

A concurrency test exercised 1,000 pricing operations across eight threads and verified consistent results.

## 6. Deployment

The project includes a multi-stage Java 21 Dockerfile and Docker Compose configuration for the application and PostgreSQL. Configuration is supplied through environment variables. Actual credentials are excluded from version control.

Run with:

`docker compose up --build -d`

## 7. Assumptions and Limitations

Coupon schedules are maturity-anchored; stub periods, business-day adjustments and ex-coupon rules are not implemented. Accrued interest uses proportional accrual within a coupon period. Market-data lookup does not enforce a maximum staleness threshold. The YTM solver targets conventional positive bullet-bond cash flows. Hibernate schema management currently uses `ddl-auto=update`.

## 8. AI Assistance Audit Log

AI assistance was used during development for:

- Reviewing architecture and implementation approaches.
- Discussing financial calculation logic, edge cases and numerical methods.
- Debugging implementation and environment issues.
- Suggesting test scenarios and reviewing test results.
- Assisting with Docker configuration and technical documentation.

The developer reviewed and applied changes, executed the application and tests, inspected API responses, and verified the containerized deployment. AI-generated suggestions were not treated as substitutes for execution or verification.