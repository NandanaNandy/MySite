package dev.portfolio;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** In-memory sliding window: five messages per address per hour, for a single instance. */
@Component
public class RateLimiter {

    private static final int LIMIT = 5;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final Map<String, Deque<Instant>> hits = new HashMap<>();

    public synchronized boolean allow(String key) {
        Instant now = Instant.now();
        Instant cutoff = now.minus(WINDOW);
        hits.values().removeIf(times -> times.peekLast().isBefore(cutoff));
        Deque<Instant> times = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        while (!times.isEmpty() && times.peekFirst().isBefore(cutoff)) {
            times.pollFirst();
        }
        if (times.size() >= LIMIT) {
            return false;
        }
        times.add(now);
        return true;
    }
}
