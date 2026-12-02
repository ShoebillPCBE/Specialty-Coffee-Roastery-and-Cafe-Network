
package com.beandrop.query.consumer;

import com.beandrop.query.event.BatchRegisteredEvent;
import com.beandrop.query.service.BatchProjectionService;

import tools.jackson.databind.ObjectMapper;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BatchEventConsumer {

    private final ObjectMapper objectMapper;
    private final BatchProjectionService projectionService;

    public BatchEventConsumer(
            ObjectMapper objectMapper,
            BatchProjectionService projectionService
    ) {
        this.objectMapper = objectMapper;
        this.projectionService = projectionService;
    }

    @KafkaListener(
            topics = "${beandrop.kafka.topics.batch-registered}"
    )
    public void receiveBatchRegisteredEvent(String json) {

        BatchRegisteredEvent event =
                objectMapper.readValue(
                        json,
                        BatchRegisteredEvent.class
                );

        System.out.println(
                "Received batch event: " + event.batchId()
        );

        projectionService.registerBatch(event);
    }
}
