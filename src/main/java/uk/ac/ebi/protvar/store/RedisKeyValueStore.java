package uk.ac.ebi.protvar.store;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "app.cache", havingValue = "redis", matchIfMissing = true)
@RequiredArgsConstructor
public class RedisKeyValueStore implements KeyValueStore {
    private final RedisTemplate<String, Object> redisTemplate;

    public Object get(String key) { return redisTemplate.opsForValue().get(key); }
    public void set(String key, Object value, Duration ttl) { redisTemplate.opsForValue().set(key, value, ttl); }
    public boolean setIfAbsent(String key, Object value, Duration ttl) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, ttl));
    }
    public long increment(String key, long delta) {
        return Optional.ofNullable(redisTemplate.opsForValue().increment(key, delta)).orElse(0L);
    }
    public void expire(String key, Duration ttl) { redisTemplate.expire(key, ttl); }
    public void listPush(String key, Object value) { redisTemplate.opsForList().leftPush(key, value); }
    public void listTrim(String key, long start, long end) { redisTemplate.opsForList().trim(key, start, end); }
    public List<Object> listRange(String key, long start, long end) {
        return Optional.ofNullable(redisTemplate.opsForList().range(key, start, end)).orElse(List.of());
    }
    public Set<String> keysWithPrefix(String prefix) {
        return Optional.ofNullable(redisTemplate.keys(prefix + "*")).orElse(Set.of());
    }
    public void delete(Collection<String> keys) { redisTemplate.delete(keys); }
}
