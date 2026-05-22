package sk.sevec.task.routing.service;

import sk.sevec.task.routing.dto.CountryRecord;

import java.util.*;
import java.util.stream.Collectors;


public final class CountryGraph {

    private final Map<String, Set<String>> adjacency;

    private CountryGraph(Map<String, Set<String>> adjacency) {
        this.adjacency = adjacency;
    }

    public static CountryGraph from(Collection<CountryRecord> records) {
        if (records == null || records.isEmpty()) {
            return new CountryGraph(Map.of());
        }

        Map<String, Set<String>> mutable = new HashMap<>(records.size() * 2);

        for (CountryRecord record : records) {
            if (record == null || record.cca3() == null) {
                continue;
            }

            Set<String> neighbours = mutable.computeIfAbsent(
                    record.cca3(),
                    key -> new HashSet<>()
            );

            if (record.borders() != null) {
                record.borders()
                        .stream()
                        .filter(Objects::nonNull)
                        .forEach(neighbours::add);
            }
        }

        Map<String, Set<String>> immutable = mutable.entrySet()
                .stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Set.copyOf(entry.getValue())
                ));

        return new CountryGraph(immutable);
    }

    public boolean contains(String cca3) {
        return adjacency.containsKey(cca3);
    }

    public Set<String> neighbours(String cca3) {
        return adjacency.getOrDefault(cca3, Collections.emptySet());
    }

    public int size() {
        return adjacency.size();
    }
}
