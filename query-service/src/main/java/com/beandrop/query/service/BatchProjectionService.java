
package com.beandrop.query.service;

import com.beandrop.query.event.BatchRegisteredEvent;
import com.beandrop.query.freshness.FreshnessCalculator;
import com.beandrop.query.freshness.FreshnessStatus;
import com.beandrop.query.projection.BatchProjection;
import com.beandrop.query.repository.BatchRedisRepository;

import org.springframework.stereotype.Service;

@Service
public class BatchProjectionService {

    private final BatchRedisRepository repository;
    private final FreshnessCalculator freshnessCalculator;

    public BatchProjectionService(
            BatchRedisRepository repository,
            FreshnessCalculator freshnessCalculator
    ) {
        this.repository = repository;
        this.freshnessCalculator = freshnessCalculator;
    }

    public void registerBatch(BatchRegisteredEvent event) {

        FreshnessStatus freshnessStatus =
                freshnessCalculator.calculate(
                        event.ingredientCategory(),
                        event.roastDate(),
                        event.openedAt(),
                        event.expiryDate()
                );

        BatchProjection projection = new BatchProjection(
                event.eventId(),
                event.eventType(),
                event.timestamp(),
                event.batchId(),
                event.roasteryId(),
                event.ingredientCategory(),
                event.ingredientName(),
                event.origin(),
                event.process(),
                event.roastDate(),
                event.quantity(),
                event.unit(),
                event.cafeId(),
                event.openedAt(),
                event.expiryDate(),
                freshnessStatus
        );

        repository.save(projection);

        System.out.println(
                "Batch saved in Redis: "
                        + event.batchId()
                        + " | Freshness: "
                        + freshnessStatus
        );
    }
}
