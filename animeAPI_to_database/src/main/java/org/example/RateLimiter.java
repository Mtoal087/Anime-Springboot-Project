package org.example;

import java.util.concurrent.TimeUnit;

/**
 * Simple rate limiter to control the number of requests per second.
 * Ensures we don't exceed the API rate limit (3 requests/second for Jikan).
 */
public class RateLimiter {
    private final double permitsPerSecond;
    private long nextFreeTicketMicros;
    private final Object mutex = new Object();

    public RateLimiter(double permitsPerSecond) {
        this.permitsPerSecond = permitsPerSecond;
        this.nextFreeTicketMicros = System.nanoTime() / 1000; // Convert to microseconds
    }

    public void acquire() throws InterruptedException {
        acquire(1);
    }

    public void acquire(int permits) throws InterruptedException {
        if (permits <= 0) {
            throw new IllegalArgumentException("Permits must be positive");
        }
        
        synchronized (mutex) {
            long nowMicros = System.nanoTime() / 1000;
            
            // Calculate when this request can be allowed
            long waitMicros = Math.max(0, nextFreeTicketMicros - nowMicros);
            
            if (waitMicros > 0) {
                // For sub-millisecond waits, use busy-wait for precision
                if (waitMicros < 1000) {
                    long waitUntil = System.nanoTime() + (waitMicros * 1000);
                    while (System.nanoTime() < waitUntil) {
                        Thread.yield();
                    }
                } else {
                    // For longer waits, use sleep
                    TimeUnit.MICROSECONDS.sleep(waitMicros);
                }
                nowMicros = System.nanoTime() / 1000;
            }
            
            // Calculate interval between requests: 1 second / permitsPerSecond
            long intervalMicros = (long) (1_000_000 / permitsPerSecond);
            nextFreeTicketMicros = Math.max(nextFreeTicketMicros, nowMicros) + (intervalMicros * permits);
        }
    }
}
