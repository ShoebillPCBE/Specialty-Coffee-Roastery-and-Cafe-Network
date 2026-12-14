package com.beandrop.query.controller;

import com.beandrop.query.projection.BatchProjection;
import com.beandrop.query.repository.BatchRedisRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/batches")
public class BatchController {

    private final BatchRedisRepository repository;

    public BatchController(BatchRedisRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<BatchProjection> listBatches(
            @RequestParam(required = false) String cafeId
    ) {
        if (cafeId == null || cafeId.isBlank()) {
            return repository.findAll();
        }
        return repository.findByCafeId(cafeId);
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<BatchProjection> getBatch(
            @PathVariable String batchId
    ) {
        return repository.findById(batchId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}