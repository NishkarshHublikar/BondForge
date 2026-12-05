package com.bondforge.engine;

import com.bondforge.model.BondTerms;
import com.bondforge.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CouponScheduleTest {

    private BondTerms createBond(int frequency) {

        return new BondTerms(
                "BOND-001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2030, 1, 1),
                frequency,
                DayCountConvention.ACT_365_FIXED,
                "INR"
        );
    }

    @Test
    void shouldGenerateSemiAnnualSchedule() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(2));

        assertEquals(10, dates.size());

        assertEquals(
                LocalDate.of(2025, 7, 1),
                dates.get(0)
        );

        assertEquals(
                LocalDate.of(2030, 1, 1),
                dates.get(9)
        );
    }

    @Test
    void shouldGenerateAnnualSchedule() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(1));

        assertEquals(5, dates.size());

        assertEquals(
                LocalDate.of(2026, 1, 1),
                dates.get(0)
        );
    }

    @Test
    void shouldGenerateQuarterlySchedule() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(4));

        assertEquals(20, dates.size());
    }

    @Test
    void shouldGenerateMonthlySchedule() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(12));

        assertEquals(60, dates.size());
    }

    @Test
    void shouldReturnChronologicalDates() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(2));

        for (int i = 1; i < dates.size(); i++) {

            assertTrue(
                    dates.get(i).isAfter(dates.get(i - 1))
            );
        }
    }

    @Test
    void shouldIncludeMaturityDate() {

        List<LocalDate> dates =
                CouponSchedule.generate(createBond(2));

        assertEquals(
                LocalDate.of(2030, 1, 1),
                dates.get(dates.size() - 1)
        );
    }
}