package com.flexisaf.secure_school_chat.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class RequestRateLimiter {
    private static final class Bucket {
        private final ArrayDeque<Instant> requests = new ArrayDeque<>();
    }

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void check(String key, int maximumRequests, Duration window) {
        Instant now = Instant.now();
        Bucket bucket = buckets.computeIfAbsent(key, ignored -> new Bucket());
        synchronized (bucket) {
            Instant cutoff = now.minus(window);
            while (!bucket.requests.isEmpty() && !bucket.requests.peekFirst().isAfter(cutoff)) {
                bucket.requests.removeFirst();
            }
            if (bucket.requests.size() >= maximumRequests) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests");
            }
            bucket.requests.addLast(now);
        }
    }
}
