
package com.beandrop.query.repository;

import com.beandrop.query.projection.BatchProjection;

import tools.jackson.databind.ObjectMapper;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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
}
