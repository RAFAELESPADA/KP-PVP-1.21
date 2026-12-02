package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** Monotonic, thread-safe cooldown state independent of Bukkit. */
public final class CooldownRegistry<K> {
    private final ConcurrentHashMap<K, Long> deadlines = new ConcurrentHashMap<>();
    private final LongSupplier nanoTime;

    public CooldownRegistry(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    public void start(K key, int seconds) {
        if (seconds <= 0) {
            clear(key);
            return;
        }
        deadlines.put(key, nanoTime.getAsLong() + TimeUnit.SECONDS.toNanos(seconds));
    }

    public long remainingSeconds(K key) {
        Long deadline = deadlines.get(key);
        if (deadline == null) return 0;
        long left = deadline - nanoTime.getAsLong();
        if (left <= 0) {
            deadlines.remove(key, deadline);
            return 0;
        }
        return 1 + (left - 1) / 1_000_000_000L;
    }

    public boolean active(K key) { return remainingSeconds(key) > 0; }
    public void clear(K key) { deadlines.remove(key); }
    public void clearAll() { deadlines.clear(); }
    public void pruneExpired() {
        long now = nanoTime.getAsLong();
        deadlines.forEach((key, deadline) -> {
            if (deadline - now <= 0) deadlines.remove(key, deadline);
        });
    }
}
