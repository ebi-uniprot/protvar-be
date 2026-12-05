package uk.ac.ebi.protvar.store;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * The few key-value operations the BE uses outside the Spring cache (download status and counters, rate limits,
 * dev report). Implemented with Redis; {@code app.cache} other than redis switches the Redis beans (this and the
 * Spring cache) off, so another implementation can be supplied. Errors propagate; callers already treat them as
 * best-effort.
 */
public interface KeyValueStore {
    Object get(String key);
    void set(String key, Object value, Duration ttl);
    /** Sets the value only if the key is absent; true if it was set. */
    boolean setIfAbsent(String key, Object value, Duration ttl);
    /** Adds delta (a missing key counts as 0) and returns the new value. */
    long increment(String key, long delta);
    default long increment(String key) { return increment(key, 1); }
    void expire(String key, Duration ttl);
    /** Adds to the head of a list. */
    void listPush(String key, Object value);
    /** Keeps only elements start..end (inclusive, as Redis LTRIM). */
    void listTrim(String key, long start, long end);
    /** Elements start..end (inclusive; -1 = last, as Redis LRANGE). */
    List<Object> listRange(String key, long start, long end);
    Set<String> keysWithPrefix(String prefix);
    void delete(Collection<String> keys);
}
