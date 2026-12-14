package com.beandrop.query.repository;

import com.beandrop.query.projection.BatchProjection;
import tools.jackson.databind.ObjectMapper;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Repository
public class BatchRedisRepository {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public BatchRedisRepository(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void save(BatchProjection projection) {
        String key = "batch:" + projection.batchId();
        String json = objectMapper.writeValueAsString(projection);
        redisTemplate.opsForValue().set(key, json);
    }

    public Optional<BatchProjection> findById(String batchId) {
        String key = "batch:" + batchId;
        String json = redisTemplate.opsForValue().get(key);

        if (json == null) {
            return Optional.empty();
        }

        BatchProjection projection =
                objectMapper.readValue(json, BatchProjection.class);

        return Optional.of(projection);
    }

    public List<BatchProjection> findAll() {
        Set<String> keys = redisTemplate.keys("batch:*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<String> values = redisTemplate.opsForValue().multiGet(keys);
        if (values == null) {
            return List.of();
        }

        return values.stream()
                .filter(Objects::nonNull)
                .map(json -> objectMapper.readValue(json, BatchProjection.class))
                .toList();
    }

    public List<BatchProjection> findByCafeId(String cafeId) {
        return findAll().stream()
                .filter(b -> b.cafeId() != null && b.cafeId().equalsIgnoreCase(cafeId))
                .toList();
    }
}