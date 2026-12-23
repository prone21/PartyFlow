package it.uniroma2.partyflow.utilities;

import it.uniroma2.partyflow.models.Hangout;

import java.util.HashMap;
import java.util.Map;

//TODO manca solo il javadaoc

public class HangoutsCache {

    // it's a map and not a set because I want to retrive ad element
    // by a key that identifies it.
    private final Map<String, Hangout> cache = new HashMap<>();

    // Stores a single hangout in the cache.
    public void cacheHangout(Hangout hangout) {
        this.cache.put(hangout.getHangoutName(), hangout);
    }

    // Stores multiple hangouts in the cache.
    public void cacheHangouts(Map<String, Hangout> hangouts) {
        this.cache.putAll(hangouts);
    }

    // Retrieves the hangout from the cache.
    // Returns null if the hangout is not present.
    public Hangout getHangout(String hangoutName) {
        return this.cache.get(hangoutName);
    }

    // Checks whether a hangout is present in the cache.
    public boolean containsHangout(String hangoutName) {
        return this.cache.containsKey(hangoutName);
    }

    // Invalidates a specific cached hangout.
    public void invalidateHangout(String hangoutName) {
        this.cache.remove(hangoutName);
    }

    // Invalidates all cached hangouts.
    public void clear() {
        this.cache.clear();
    }

    // Checks whether the cache contains no hangouts.
    public boolean isEmpty() {
        return this.cache.isEmpty();
    }

    // Returns an unmodifiable copy of the entire cache.
    public Map<String, Hangout> getAllHangouts() {
        return Map.copyOf(this.cache);
    }
}