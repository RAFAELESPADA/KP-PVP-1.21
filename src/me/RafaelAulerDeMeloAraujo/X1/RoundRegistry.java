package me.RafaelAulerDeMeloAraujo.X1;

import java.util.UUID;
import java.util.Objects;

/** One configured arena, one reservation; callbacks must identify their round. */
public final class RoundRegistry {
    public record Round(UUID id, UUID first, UUID second) {
        public boolean contains(UUID player) { return first.equals(player) || second.equals(player); }
        public UUID opponent(UUID player) {
            if (first.equals(player)) return second;
            if (second.equals(player)) return first;
            return null;
        }
    }
    private Round round;
    private boolean live;

    public synchronized Round reserve(UUID first, UUID second) {
        Objects.requireNonNull(first);
        Objects.requireNonNull(second);
        if (round != null || first.equals(second)) return null;
        round = new Round(UUID.randomUUID(), first, second);
        live = false;
        return round;
    }

    public synchronized Round current(UUID player) {
        return round != null && round.contains(player) ? round : null;
    }
    public synchronized boolean current(Round expected) {
        return expected != null && expected.equals(round);
    }
    public synchronized boolean start(Round expected) {
        if (!current(expected) || live) return false;
        live = true;
        return true;
    }
    public synchronized boolean live(Round expected) { return current(expected) && live; }
    public synchronized boolean mayFight(UUID first, UUID second) {
        return live && round != null && second.equals(round.opponent(first));
    }
    public synchronized boolean finish(Round expected) {
        if (!current(expected)) return false;
        round = null;
        live = false;
        return true;
    }
}
