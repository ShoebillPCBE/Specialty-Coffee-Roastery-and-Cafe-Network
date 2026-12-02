
package com.beandrop.query.projection;

import com.beandrop.query.freshness.FreshnessStatus;

public record BatchProjection(

        String eventId,
        String eventType,
        String timestamp,

        String batchId,
        String roasteryId,

        String ingredientCategory,
        String ingredientName,

        String origin,
        String process,

        String roastDate,

        double quantity,
        String unit,

        String cafeId,

        String openedAt,
        String expiryDate,

        FreshnessStatus freshnessStatus

) {}
