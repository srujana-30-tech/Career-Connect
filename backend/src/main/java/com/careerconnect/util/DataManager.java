package com.careerconnect.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A reusable, type-safe generic data manager used by both JobService
 * and ApplicationService.
 *
 * // ADVANCED JAVA CONCEPT: Generics
 * By declaring the type parameter <T>, the same class works safely with
 * Job objects (DataManager<Job>) and Application objects (DataManager<Application>)
 * without duplicating code or doing unsafe Object casting.
 *
 * @param <T> the type of model managed (e.g., Job, Application)
 */
public class DataManager<T> {

    // ADVANCED JAVA CONCEPT: Collection Framework (ArrayList)
    private final ArrayList<T> items = new ArrayList<>();

    // Extractor function used to read each item's String ID without casting
    private final Function<T, String> idExtractor;

    public DataManager(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    /**
     * Adds an item to the internal list (replaces if an item with the same ID already exists).
     */
    public synchronized void add(T item) {
        if (item == null) {
            return;
        }
        String newId = idExtractor.apply(item);
        if (newId != null) {
            items.removeIf(existing -> newId.equals(idExtractor.apply(existing)));
        }
        items.add(item);
    }

    /**
     * Replaces all stored items with a new collection of items.
     */
    public synchronized void replaceAll(List<T> newItems) {
        items.clear();
        if (newItems != null) {
            for (T item : newItems) {
                add(item);
            }
        }
    }

    /**
     * Returns a shallow copy of all managed items so callers cannot mutate the internal list.
     */
    public synchronized List<T> getAll() {
        return new ArrayList<>(items);
    }

    /**
     * Searches for an item by its String ID using the idExtractor.
     */
    public synchronized Optional<T> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        String target = id.trim();
        for (T item : items) {
            String currentId = idExtractor.apply(item);
            if (currentId != null && currentId.equals(target)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    /**
     * Filters managed items using a type-safe Predicate<T>.
     *
     * // ADVANCED JAVA CONCEPT: Generics
     * Accepts any boolean test on T (e.g., job -> job.getJobType() == JobType.INTERNSHIP).
     */
    public synchronized List<T> filter(Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        if (predicate == null) {
            return new ArrayList<>(items);
        }
        for (T item : items) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Removes an item matching the given ID, returning true if an item was removed.
     */
    public synchronized boolean removeById(String id) {
        if (id == null) {
            return false;
        }
        return items.removeIf(item -> id.equals(idExtractor.apply(item)));
    }

    /**
     * Removes all items from the manager.
     */
    public synchronized void clear() {
        items.clear();
    }

    /**
     * Returns the current number of stored items.
     */
    public synchronized int size() {
        return items.size();
    }
}
