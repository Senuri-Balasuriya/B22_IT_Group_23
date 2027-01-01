package group23.utils;

import java.util.concurrent.atomic.AtomicLong;

/** Names that have not been used before, so scenarios do not clash. */
public final class Names {
    private static final AtomicLong SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100_000_000);

    private Names() {}

    public static String unique(String prefix) {
        return prefix + (SEQUENCE.incrementAndGet() % 100_000_000);
    }
}
