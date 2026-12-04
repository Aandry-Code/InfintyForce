package com.infiniteforce.gym.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio thread-safe de limitacion de peticiones por IP para proteger
 * el endpoint de inicio de sesion contra ataques de fuerza bruta.
 */
@Service
public class LoginRateLimiterService {

    private final ConcurrentHashMap<String, Deque<Instant>> attemptsByIp = new ConcurrentHashMap<>();

    @Value("${app.security.login-rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${app.security.login-rate-limit.max-attempts:5}")
    private int maxAttempts;

    @Value("${app.security.login-rate-limit.window-minutes:15}")
    private long windowMinutes;

    public boolean tryConsume(String clientIp) {
        if (!enabled) {
            return true;
        }

        String key = (clientIp == null || clientIp.isBlank()) ? "unknown" : clientIp.trim();
        Instant now = Instant.now();
        Instant cutoff = now.minus(Duration.ofMinutes(windowMinutes));

        Deque<Instant> timestamps = attemptsByIp.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxAttempts) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    public void resetAll() {
        attemptsByIp.clear();
    }
}
