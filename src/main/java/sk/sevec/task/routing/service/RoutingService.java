package sk.sevec.task.routing.service;

import sk.sevec.task.routing.exception.NoLandRouteException;
import sk.sevec.task.routing.exception.UnknownCountryException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class RoutingService {

    private final CountryGraph graph;

    public RoutingService(CountryGraph graph) {
        this.graph = graph;
    }

    public List<String> findShortestRoute(String origin, String destination) {
        String from = normalize(origin);
        String to = normalize(destination);

        if (!graph.contains(from)) {
            throw new UnknownCountryException(origin);
        }
        if (!graph.contains(to)) {
            throw new UnknownCountryException(destination);
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        // začínam hľadať najkratšiu trasu z oboch strán
        Map<String, String> predFwd = new HashMap<>();
        Map<String, String> predBwd = new HashMap<>();
        predFwd.put(from, from);
        predBwd.put(to, to);

        Set<String> frontierFwd = new HashSet<>();
        Set<String> frontierBwd = new HashSet<>();
        frontierFwd.add(from);
        frontierBwd.add(to);

        while (!frontierFwd.isEmpty() && !frontierBwd.isEmpty()) {
            // expandujem menšiu frontu
            if (frontierFwd.size() <= frontierBwd.size()) {
                SearchResult result = expand(frontierFwd, predFwd, predBwd);
                if (result.meeting() != null) {
                    return reconstructPath(result.meeting(), predFwd, predBwd, from, to);
                }
                frontierFwd = result.nextFrontier();
            } else {
                SearchResult result = expand(frontierBwd, predBwd, predFwd);
                if (result.meeting() != null) {
                    return reconstructPath(result.meeting(), predFwd, predBwd, from, to);
                }
                frontierBwd = result.nextFrontier();
            }
        }

        throw new NoLandRouteException(from, to);
    }

    private SearchResult expand(Set<String> frontier,
                                Map<String, String> ownPred,
                                Map<String, String> otherPred) {
        Set<String> nextFrontier = new HashSet<>();
        for (String node : frontier) {
            // hľadám susedov
            for (String neighbour : graph.neighbours(node)) {
                if (ownPred.containsKey(neighbour)) {
                    continue;
                }
                ownPred.put(neighbour, node);

                // porovnávam s druhou stranou či sme sa nestretli
                if (otherPred.containsKey(neighbour)) {
                    return new SearchResult(neighbour, nextFrontier);
                }
                nextFrontier.add(neighbour);
            }
        }
        return new SearchResult(null, nextFrontier);
    }

    private static String normalize(String cca3) {
        if (cca3 == null) {
            throw new UnknownCountryException("null");
        }
        return cca3.trim().toUpperCase(Locale.ROOT);
    }

    private static List<String> reconstructPath(String meeting,
                                                Map<String, String> predFwd,
                                                Map<String, String> predBwd,
                                                String from,
                                                String to) {
        // skladám cestu: od stretu k from, otočím
        List<String> forward = new ArrayList<>();
        String node = meeting;
        while (!node.equals(from)) {
            forward.add(node);
            node = predFwd.get(node);
        }
        forward.add(from);
        Collections.reverse(forward);

        // a od stretu k to
        List<String> backward = new ArrayList<>();
        node = meeting;
        while (!node.equals(to)) {
            node = predBwd.get(node);
            backward.add(node);
        }

        List<String> result = new ArrayList<>(forward.size() + backward.size());
        result.addAll(forward);
        result.addAll(backward);
        return List.copyOf(result);
    }

    private record SearchResult(String meeting, Set<String> nextFrontier) {
    }
}
