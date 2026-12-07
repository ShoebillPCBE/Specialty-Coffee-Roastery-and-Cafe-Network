package ro.upt.cafe.command.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import ro.upt.cafe.command.domain.IngredientBatch;
import ro.upt.cafe.command.events.BatchStockUpdatedEvent;
import ro.upt.cafe.command.repository.BatchRepository;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/batches")
@CrossOrigin(origins = "*")
public class BatchController {

    private final BatchRepository batchRepo;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public BatchController(BatchRepository batchRepo, KafkaTemplate<String, Object> kafkaTemplate) {
        this.batchRepo = batchRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public List<IngredientBatch> getAllBatches() {
        return batchRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<IngredientBatch> registerBatch(@RequestBody IngredientBatch batch) {
        IngredientBatch saved = batchRepo.save(batch);

        kafkaTemplate.send("cafe.stock.events", saved.getCafeId(), new BatchStockUpdatedEvent(
                saved.getBatchId(),
                saved.getCafeId(),
                saved.getCategory().name(),
                saved.getRemainingQuantity(),
                saved.getRoastOrOpenDate(),
                saved.getExpiryDate(),
                Instant.now()
        ));

        return ResponseEntity.ok(saved);
    }
}