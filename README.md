# BondForge

**BondForge** is a Java-based fixed-income bond pricing engine built with Spring Boot and PostgreSQL. It provides bond cash-flow generation, present-value pricing, yield-to-maturity calculation, accrued interest, duration, convexity and market-data-driven valuation through REST APIs.

## Features

- **Bond modelling:** Immutable bond terms with validation for face value, coupon rate, dates, coupon frequency, currency and day-count convention.
- **Day-count conventions:** ACT/360, ACT/365 Fixed, 30/360 US and ACT/ACT ISDA.
- **Coupon schedules:** Maturity-anchored coupon schedules supporting annual, semi-annual, quarterly and monthly frequencies.
- **Cash-flow generation:** Coupon payments, principal repayment at maturity and irregular first coupon periods.
- **Bond pricing:** Present value of future cash flows using periodic market yields and fractional discount periods.
- **Accrued interest:** Dirty price, accrued interest and clean price calculation.
- **Yield to maturity:** Numerical YTM solver using bisection.
- **Risk analytics:** Macaulay duration, modified duration and convexity.
- **Price elasticity:** Midpoint (arc) price elasticity calculation with elastic, inelastic and unit-elastic classification.
- **Market data:** Store and retrieve historical market yields and price bonds using the latest eligible quote.
- **Persistence:** PostgreSQL-backed bond and market-data storage.
- **Containerization:** Multi-stage Docker build and Docker Compose deployment.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 |
| Build | Maven |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL 18 |
| API | Spring MVC, REST, JSON |
| Validation | Jakarta Bean Validation |
| Deployment | Docker, Docker Compose |
| Testing | JUnit 5, Spring Boot Test |

## Architecture

The application is organized into the following layers:

- `model` â€” bond terms and day-count conventions.
- `engine` â€” pricing, coupon schedules, cash flows, accrued interest, YTM and risk analytics.
- `api` â€” REST controllers and request/response models.
- `persistence` â€” JPA entities, repositories and services.

**Request flow:**

REST Controller â†’ Validation â†’ Bond Engine / Persistence Services â†’ PostgreSQL (when required) â†’ JSON Response.

The core pricing engine is implemented using stateless calculation methods, allowing pricing operations to execute concurrently without shared mutable pricing state.

## REST API

Base URL: `http://localhost:8080`

### Bond management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/bonds` | Register a bond |
| GET | `/api/v1/bonds` | List registered bonds |
| GET | `/api/v1/bonds/{bondId}` | Retrieve a bond |

Example bond registration:

```json
{
  "bondId": "BF-001",
  "faceValue": 1000,
  "annualCouponRate": 0.08,
  "issueDate": "2026-01-01",
  "maturityDate": "2031-01-01",
  "couponFrequency": 2,
  "dayCountConvention": "ACT_ACT_ISDA",
  "currency": "INR"
}
```

### Pricing and analytics

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/bonds/price` | Calculate present value, risk metrics and future cash flows |
| POST | `/api/v1/bonds/price-with-accrued-interest` | Calculate dirty price, accrued interest and clean price |
| POST | `/api/v1/bonds/ytm` | Calculate yield to maturity from market price |

Pricing requests use the bond terms together with:

- `valuationDate`
- `annualMarketYield`

The YTM request uses `marketPrice` instead of `annualMarketYield`.

### Market data

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/bonds/{bondId}/market-data` | Save a market yield quote |
| GET | `/api/v1/bonds/{bondId}/market-data/latest?valuationDate={date}` | Retrieve the latest eligible quote |
| POST | `/api/v1/bonds/{bondId}/price-from-market?valuationDate={date}` | Price using the latest eligible quote |

Market-data requests contain `valuationDate`, `annualMarketYield` and `source`.

### Health check

`GET /actuator/health`

## Running Locally

### Prerequisites

- Java 21 or later
- PostgreSQL 18
- Git

Create a PostgreSQL database named `bondforge`, then configure the database connection in `src/main/resources/application.properties` or through environment variables.

Set the database password in PowerShell:

```powershell
$env:DB_PASSWORD = "your_database_password"
```

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

## Running with Docker

### Prerequisites

- Docker Desktop with the Docker Compose plugin

1. Clone the repository.
2. Create a local `.env` file from the example:

```powershell
Copy-Item .env.example .env
```

3. Edit `.env` and set your own database password:

```dotenv
DB_PASSWORD=your_database_password
```

4. Build and start the application:

```powershell
docker compose up --build -d
```

5. Verify the containers:

```powershell
docker compose ps
```

6. Check application health:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

The application is available at `http://localhost:8080`.

Stop the containers without deleting the database volume:

```powershell
docker compose down
```

To remove the database volume as well, use `docker compose down -v`. This permanently deletes the persisted container database data.

## Testing

Run the complete test suite:

```powershell
.\mvnw.cmd clean test
```

The test suite covers:

- Bond term validation
- Day-count calculations
- Coupon schedule generation
- Cash-flow generation
- Bond pricing
- Accrued interest
- Risk metrics
- YTM calculation
- REST API and persistence integration
- Concurrent pricing consistency
- A local pricing performance benchmark

Latest verified clean test run: **63 tests, 0 failures and 0 errors**.

### Performance measurement

A local single-thread pricing microbenchmark uses 2,000 warm-up operations followed by 10,000 measured operations.

One recorded run:

| Metric | Result |
|---|---:|
| Throughput | 57,688 operations/sec |
| p50 latency | 13.2 Âµs |
| p95 latency | 24.8 Âµs |
| p99 latency | 55.9 Âµs |

These are machine-specific microbenchmark results, not production throughput guarantees or formal JMH measurements.

## Assumptions and Limitations

- Coupon schedules are maturity-anchored and support an irregular first coupon period. Configurable short/long first and final stub conventions are not implemented.
- Business-day adjustments and ex-coupon date handling are not implemented.
- Accrued interest is calculated proportionally within the coupon period using the selected day-count convention.
- Pricing uses fractional discount periods derived from the selected day-count convention.
- The YTM solver is designed for conventional positive bullet-bond cash flows and does not guarantee a unique solution for non-standard cash-flow structures.
- Market-data retrieval selects the latest quote on or before the requested valuation date. No maximum quote-staleness threshold is currently enforced.
- Database schema creation/update uses Hibernate's `ddl-auto=update`.

## Project Structure

```text
bondforge/
â”œâ”€â”€ .mvn/
â”œâ”€â”€ src/
â”‚   â”œâ”€â”€ main/
â”‚   â”‚   â”œâ”€â”€ java/com/bondforge/
â”‚   â”‚   â”‚   â”œâ”€â”€ api/
â”‚   â”‚   â”‚   â”œâ”€â”€ engine/
â”‚   â”‚   â”‚   â”œâ”€â”€ model/
â”‚   â”‚   â”‚   â””â”€â”€ persistence/
â”‚   â”‚   â””â”€â”€ resources/
â”‚   â””â”€â”€ test/
â”œâ”€â”€ .dockerignore
â”œâ”€â”€ .env.example
â”œâ”€â”€ .gitignore
â”œâ”€â”€ Dockerfile
â”œâ”€â”€ compose.yaml
â”œâ”€â”€ mvnw
â”œâ”€â”€ mvnw.cmd
â””â”€â”€ pom.xml
```

## License

Developed as part of the Yubi Engineering Campus Challenge.
