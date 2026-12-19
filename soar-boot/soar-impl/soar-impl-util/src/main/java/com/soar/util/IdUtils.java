package com.soar.util;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple snowflake-like id generator for bigint primary keys.
 */
public final class IdUtils {
    private static final AtomicLong LAST_MILLIS = new AtomicLong();
    private static final AtomicInteger SEQUENCE = new AtomicInteger();
    private static final int SEQUENCE_MASK = 0x3FF;

    private IdUtils() {
    }

    public static synchronized long nextId() {
        long now = System.currentTimeMillis();
        long last = LAST_MILLIS.get();
        if (now == last) {
            int seq = (SEQUENCE.incrementAndGet()) & SEQUENCE_MASK;
            if (seq == 0) {
                do {
                    now = System.currentTimeMillis();
                } while (now <= last);
                LAST_MILLIS.set(now);
                SEQUENCE.set(0);
                return (now << 10);
            }
            return (now << 10) | seq;
        }
        LAST_MILLIS.set(now);
        SEQUENCE.set(0);
        return (now << 10);
    }

    public static String nextIdStr() {
        return String.valueOf(nextId());
    }
}
