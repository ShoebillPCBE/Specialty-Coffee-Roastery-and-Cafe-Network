
package com.beandrop.query.freshness;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

@Component
public class FreshnessCalculator {

    // Main method: calculates freshness using today's date.
    public FreshnessStatus calculate(
            String ingredientCategory,
            String roastDate,
            String openedAt,
            String expiryDate
    ) {
        return calculate(
                ingredientCategory,
                roastDate,
                openedAt,
                expiryDate,
                LocalDate.now()
        );
    }

    // Overloaded method: allows us to specify today's date for testing.
    public FreshnessStatus calculate(
            String ingredientCategory,
            String roastDate,
            String openedAt,
            String expiryDate,
            LocalDate today
    ) {

        if (ingredientCategory == null || ingredientCategory.isBlank()) {
            return FreshnessStatus.UNKNOWN;
        }

        String category = ingredientCategory
                .trim()
                .toUpperCase()
                .replace(" ", "_")
                .replace("-", "_");

        return switch (category) {

            case "COFFEE" ->
                    calculateCoffee(roastDate, today);

            case "MATCHA" ->
                    calculateMatcha(openedAt, today);

            case "DAIRY",
                 "MILK",
                 "ALTERNATIVE_MILK",
                 "OAT_MILK",
                 "SOY_MILK",
                 "ALMOND_MILK" ->
                    calculatePerishable(expiryDate, today);

            case "TEA",
                 "HOT_CHOCOLATE" ->
                    calculatePerishable(expiryDate, today);

            default -> FreshnessStatus.UNKNOWN;
        };
    }

    private FreshnessStatus calculateCoffee(
            String roastDate,
            LocalDate today
    ) {

        LocalDate roast = parseDate(roastDate);

        if (roast == null) {
            return roastDate == null || roastDate.isBlank()
                    ? FreshnessStatus.UNKNOWN
                    : FreshnessStatus.INVALID_DATE;
        }

        if (roast.isAfter(today)) {
            return FreshnessStatus.INVALID_DATE;
        }

        long daysSinceRoasting =
                ChronoUnit.DAYS.between(roast, today);

        if (daysSinceRoasting < 7) {
            return FreshnessStatus.DEGASSING;
        }

        if (daysSinceRoasting <= 21) {
            return FreshnessStatus.FRESH;
        }

        return FreshnessStatus.AGING;
    }

    private FreshnessStatus calculateMatcha(
            String openedAt,
            LocalDate today
    ) {

        LocalDate opened = parseDate(openedAt);

        if (opened == null) {
            return openedAt == null || openedAt.isBlank()
                    ? FreshnessStatus.UNKNOWN
                    : FreshnessStatus.INVALID_DATE;
        }

        if (opened.isAfter(today)) {
            return FreshnessStatus.INVALID_DATE;
        }

        long daysSinceOpening =
                ChronoUnit.DAYS.between(opened, today);

        if (daysSinceOpening <= 30) {
            return FreshnessStatus.FRESH;
        }

        return FreshnessStatus.AGING;
    }

    private FreshnessStatus calculatePerishable(
            String expiryDate,
            LocalDate today
    ) {

        LocalDate expiry = parseDate(expiryDate);

        if (expiry == null) {
            return expiryDate == null || expiryDate.isBlank()
                    ? FreshnessStatus.UNKNOWN
                    : FreshnessStatus.INVALID_DATE;
        }

        long daysUntilExpiry =
                ChronoUnit.DAYS.between(today, expiry);

        if (daysUntilExpiry < 0) {
            return FreshnessStatus.EXPIRED;
        }

        if (daysUntilExpiry <= 3) {
            return FreshnessStatus.EXPIRING_SOON;
        }

        return FreshnessStatus.FRESH;
    }

    private LocalDate parseDate(String date) {

        if (date == null || date.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }
}
