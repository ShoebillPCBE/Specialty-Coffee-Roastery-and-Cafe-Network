package com.beandrop.query.controller;

import com.beandrop.query.projection.BatchProjection;
import com.beandrop.query.repository.BatchRedisRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Batch Projections",
        description = "CQRS read-side freshness and stock projections served from Redis"
)
@RestController
@RequestMapping("/api/v1/batches")
public class BatchController {

    private final BatchRedisRepository repository;

    public BatchController(BatchRedisRepository repository) {
        this.repository = repository;
    }

    @Operation(
            summary = "List batch projections",
            description = "Returns coffee and ingredient batch projections from Redis, optionally filtered by cafeId."
    )
    @ApiResponse(responseCode = "200", description = "Batch projections retrieved")
    @GetMapping
    public List<BatchProjection> listBatches(
            @Parameter(description = "Optional cafe ID filter", example = "cafe-central")
            @RequestParam(required = false) String cafeId
    ) {
        if (cafeId == null || cafeId.isBlank()) {
            return repository.findAll();
        }
        return repository.findByCafeId(cafeId);
    }

    @Operation(
            summary = "Get batch projection by ID",
            description = "Fetches a single projected batch and its computed freshness status from Redis."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Batch projection found"),
            @ApiResponse(responseCode = "404", description = "Batch projection not found", content = @Content)
    })
    @GetMapping("/{batchId}")
    public ResponseEntity<BatchProjection> getBatch(
            @Parameter(description = "Unique batch identifier", example = "BATCH-001")
            @PathVariable String batchId
    ) {
        return repository.findById(batchId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}