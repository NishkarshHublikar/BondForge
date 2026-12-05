
package com.bondforge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BondApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> send(
            String path,
            String method,
            String body
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");

        if ("GET".equals(method)) {
            builder.GET();
        } else {
            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    @Test
    void completeBondLifecycleWorksThroughRestAndPostgres() throws Exception {

        String bondId = "INTEGRATION-" +
                UUID.randomUUID().toString().substring(0, 8);

        String bondRequest = """
                {
                  "bondId": "%s",
                  "faceValue": 1000,
                  "annualCouponRate": 0.08,
                  "issueDate": "2025-01-01",
                  "maturityDate": "2030-01-01",
                  "couponFrequency": 2,
                  "dayCountConvention": "ACT_365_FIXED",
                  "currency": "INR"
                }
                """.formatted(bondId);

        // 1. Register bond
        HttpResponse<String> createResponse = send(
                "/api/v1/bonds",
                "POST",
                bondRequest
        );

        assertEquals(200, createResponse.statusCode());
        assertTrue(createResponse.body().contains(bondId));

        // 2. Retrieve persisted bond
        HttpResponse<String> getResponse = send(
                "/api/v1/bonds/" + bondId,
                "GET",
                null
        );

        assertEquals(200, getResponse.statusCode());
        assertTrue(getResponse.body().contains(bondId));

        // 3. Duplicate registration must return HTTP 409
        HttpResponse<String> duplicateResponse = send(
                "/api/v1/bonds",
                "POST",
                bondRequest
        );

        assertEquals(409, duplicateResponse.statusCode());

        // 4. Save market data
        String marketDataRequest = """
                {
                  "valuationDate": "2026-01-01",
                  "annualMarketYield": 0.10,
                  "source": "INTEGRATION-TEST"
                }
                """;

        HttpResponse<String> marketDataResponse = send(
                "/api/v1/bonds/" + bondId + "/market-data",
                "POST",
                marketDataRequest
        );

        assertEquals(200, marketDataResponse.statusCode());
        assertTrue(marketDataResponse.body().contains("INTEGRATION-TEST"));

        // 5. Retrieve latest market data
        HttpResponse<String> latestMarketData = send(
                "/api/v1/bonds/" + bondId
                        + "/market-data/latest?valuationDate=2026-01-01",
                "GET",
                null
        );

        assertEquals(200, latestMarketData.statusCode());
        assertTrue(latestMarketData.body().contains("0.10000000"));

        // 6. Calculate price using stored market data
        HttpResponse<String> marketPriceResponse = send(
                "/api/v1/bonds/" + bondId
                        + "/price-from-market?valuationDate=2026-01-01",
                "POST",
                ""
        );

        assertEquals(200, marketPriceResponse.statusCode());
        assertTrue(marketPriceResponse.body().contains("presentValue"));

        // 7. Calculate clean and dirty prices
        String pricingRequest = """
                {
                  "bondId": "%s",
                  "faceValue": 1000,
                  "annualCouponRate": 0.08,
                  "issueDate": "2025-01-01",
                  "maturityDate": "2030-01-01",
                  "couponFrequency": 2,
                  "dayCountConvention": "ACT_365_FIXED",
                  "currency": "INR",
                  "valuationDate": "2026-01-01",
                  "annualMarketYield": 0.10
                }
                """.formatted(bondId);

        HttpResponse<String> cleanDirtyResponse = send(
                "/api/v1/bonds/price-with-accrued-interest",
                "POST",
                pricingRequest
        );

        assertEquals(200, cleanDirtyResponse.statusCode());
        assertTrue(cleanDirtyResponse.body().contains("dirtyPrice"));
        assertTrue(cleanDirtyResponse.body().contains("cleanPrice"));
        assertTrue(cleanDirtyResponse.body().contains("accruedInterest"));
    }

    @Test
    void calculatesPriceElasticityThroughRestApi() throws Exception {

        String requestBody = """
                {
                  "price1": 980,
                  "quantity1": 10000,
                  "price2": 1000,
                  "quantity2": 8000
                }
                """;

        HttpResponse<String> response = send(
                "/api/v1/bonds/elasticity",
                "POST",
                requestBody
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("-11.0000000000000000"));
        assertTrue(response.body().contains("ELASTIC"));
    }
    @Test
    void rejectsNegativeDemandThroughRestApi() throws Exception {

        String requestBody = """
                {
                  "price1": 980,
                  "quantity1": -100,
                  "price2": 1000,
                  "quantity2": 8000
                }
                """;

        HttpResponse<String> response = send(
                "/api/v1/bonds/elasticity",
                "POST",
                requestBody
        );

        assertEquals(400, response.statusCode());
    }
}
