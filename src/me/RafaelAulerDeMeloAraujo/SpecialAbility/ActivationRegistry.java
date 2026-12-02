package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.concurrent.ConcurrentHashMap;

/** Conditional removal ensures old callbacks cannot consume newer activations. */
public final class ActivationRegistry<K, V> {
    private final ConcurrentHashMap<K, V> active = new ConcurrentHashMap<>();
    public boolean begin(K key, V value) { return active.putIfAbsent(key, value) == null; }
    public V get(K key) { return active.get(key); }
    public boolean finish(K key, V value) { return active.remove(key, value); }
    public V cancel(K key) { return active.remove(key); }
    public void clear() { active.clear(); }
}
