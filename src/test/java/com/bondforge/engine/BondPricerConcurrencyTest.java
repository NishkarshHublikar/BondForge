
package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BondPricerConcurrencyTest {

    @Test
    void shouldProduceConsistentPricesAcrossConcurrentThreads() throws Exception {
        BondTerms bond = new BondTerms(
                "CONCURRENCY-TEST",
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

        int threadCount = 8;
        int tasksPerThread = 125;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        try {
            BondPrice expected = BondPricer.price(
                    bond, valuationDate, marketYield
            );

            List<Callable<BondPrice>> tasks = java.util.stream.IntStream
                    .range(0, threadCount * tasksPerThread)
                    .mapToObj(i -> (Callable<BondPrice>) () ->
                            BondPricer.price(bond, valuationDate, marketYield))
                    .toList();

            List<Future<BondPrice>> results = executor.invokeAll(tasks);

            for (Future<BondPrice> result : results) {
                BondPrice actual = result.get();

                assertNotNull(actual);
                assertEquals(
                        expected.presentValue(),
                        actual.presentValue(),
                        "Concurrent pricing must produce identical present values"
                );
                assertEquals(expected.currency(), actual.currency());
                assertEquals(expected.cashFlowCount(), actual.cashFlowCount());
            }

            assertEquals(threadCount * tasksPerThread, results.size());
        } finally {
            executor.shutdownNow();
        }
    }
}
