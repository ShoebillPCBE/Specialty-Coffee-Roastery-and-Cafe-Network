
package com.beandrop.query.freshness;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FreshnessCalculatorTest {

    private final FreshnessCalculator calculator =
            new FreshnessCalculator();

    private final LocalDate today =
            LocalDate.of(2026, 12, 2);

    @Test
    void coffeeShouldBeDegassing() {

        FreshnessStatus result = calculator.calculate(
                "COFFEE",
                "2026-11-28",
                null,
                null,
                today
        );

        assertEquals(FreshnessStatus.DEGASSING, result);
    }

    @Test
    void coffeeShouldBeFresh() {

        FreshnessStatus result = calculator.calculate(
                "COFFEE",
                "2026-11-20",
                null,
                null,
                today
        );

        assertEquals(FreshnessStatus.FRESH, result);
    }

    @Test
    void coffeeShouldBeAging() {

        FreshnessStatus result = calculator.calculate(
                "COFFEE",
                "2026-10-25",
                null,
                null,
                today
        );

        assertEquals(FreshnessStatus.AGING, result);
    }

    @Test
    void matchaShouldBeFresh() {

        FreshnessStatus result = calculator.calculate(
                "MATCHA",
                null,
                "2026-11-20",
                null,
                today
        );

        assertEquals(FreshnessStatus.FRESH, result);
    }

    @Test
    void milkShouldBeExpiringSoon() {

        FreshnessStatus result = calculator.calculate(
                "DAIRY",
                null,
                null,
                "2026-12-03",
                today
        );

        assertEquals(FreshnessStatus.EXPIRING_SOON, result);
    }

    @Test
    void milkShouldBeExpired() {

        FreshnessStatus result = calculator.calculate(
                "DAIRY",
                null,
                null,
                "2026-11-30",
                today
        );

        assertEquals(FreshnessStatus.EXPIRED, result);
    }
}
