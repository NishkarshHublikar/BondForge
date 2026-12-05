
package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class BondPricerBenchmarkTest {

    @Test
    void benchmarkBondPricingLatencyAndThroughput() {
        BondTerms bond = new BondTerms(
                "BENCHMARK-BOND",
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2030, 1, 1),
                2,
                DayCountConvention.ACT_365_FIXED,
                "INR"
        );

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);
        BigDecimal marketYield = new BigDecimal("0.10");

        int warmupOperations = 2_000;
        int measuredOperations = 10_000;

        // JVM warm-up: these operations are excluded from measurements.
        for (int i = 0; i < warmupOperations; i++) {
            assertNotNull(
                    BondPricer.price(bond, valuationDate, marketYield)
            );
        }

        long[] latencies = new long[measuredOperations];

        long benchmarkStart = System.nanoTime();

        BondPrice lastPrice = null;

        for (int i = 0; i < measuredOperations; i++) {
            long operationStart = System.nanoTime();

            lastPrice = BondPricer.price(
                    bond, valuationDate, marketYield
            );

            latencies[i] = System.nanoTime() - operationStart;
        }

        long totalElapsedNanos = System.nanoTime() - benchmarkStart;

        assertNotNull(lastPrice);

        Arrays.sort(latencies);

        double throughput = measuredOperations
                / (totalElapsedNanos / 1_000_000_000.0);

        System.out.println("\n========== BONDFORGE PERFORMANCE BENCHMARK ==========");
        System.out.println("Warm-up operations : " + warmupOperations);
        System.out.println("Measured operations: " + measuredOperations);
        System.out.printf("Total time         : %.3f ms%n",
                totalElapsedNanos / 1_000_000.0);
        System.out.printf("Throughput         : %.2f operations/sec%n",
                throughput);
        System.out.printf("p50 latency        : %.3f microseconds%n",
                percentile(latencies, 0.50) / 1_000.0);
        System.out.printf("p95 latency        : %.3f microseconds%n",
                percentile(latencies, 0.95) / 1_000.0);
        System.out.printf("p99 latency        : %.3f microseconds%n",
                percentile(latencies, 0.99) / 1_000.0);
        System.out.println("=====================================================\n");
    }

    private long percentile(long[] sortedLatencies, double percentile) {
        int index = (int) Math.ceil(
                percentile * sortedLatencies.length
        ) - 1;

        return sortedLatencies[Math.max(0, index)];
    }
}
