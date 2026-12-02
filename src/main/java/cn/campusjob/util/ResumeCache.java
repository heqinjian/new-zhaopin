package cn.campusjob.util;

import cn.campusjob.common.Dto.ResumeView;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class ResumeCache {
    private static final Logger log = LoggerFactory.getLogger(ResumeCache.class);
    private final String prefix = "campus_job:resume:" + UUID.randomUUID() + ":";
    private final StringRedisTemplate redis;
    private final ObjectMapper json;
    private volatile boolean enabled = true;

    public ResumeCache(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    public ResumeView get(long userId) {
        if (!enabled) return null;
        try {
            String value = redis.opsForValue().get(prefix + userId);
            return value == null ? null : json.readValue(value, ResumeView.class);
        } catch (DataAccessException | JsonProcessingException ex) {
            log.warn("Redis 简历缓存读取失败，类型={}", ex.getClass().getSimpleName());
            return null;
        }
    }

    public void put(long userId, ResumeView resume) {
        if (!enabled || resume == null) return;
        try {
            redis.opsForValue().set(prefix + userId, json.writeValueAsString(resume), Duration.ofMinutes(10));
        } catch (DataAccessException | JsonProcessingException ex) {
            log.warn("Redis 简历缓存写入失败，类型={}", ex.getClass().getSimpleName());
        }
    }

    public void evict(long userId) {
        if (!enabled) return;
        try {
            boolean deleted = Boolean.TRUE.equals(redis.delete(prefix + userId));
            log.info("简历缓存已失效 userId={} deleted={}", userId, deleted);
        } catch (DataAccessException ex) {
            enabled = false;
            log.warn("Redis 简历缓存失效失败，本次进程改读 MySQL，类型={}", ex.getClass().getSimpleName());
        }
    }
}
