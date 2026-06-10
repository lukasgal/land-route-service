package com.lukasgal.routing.service;

import com.lukasgal.routing.exception.CountryNotFoundException;
import com.lukasgal.routing.exception.RouteNotFoundException;
import com.lukasgal.routing.repository.CountryRepository;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class RoutingService {

    private static final Logger log = LoggerFactory.getLogger(RoutingService.class);
    private static final Pattern CCA3_PATTERN = Pattern.compile("[A-Z]{3}");

    private final CountryRepository countryRepository;

    public RoutingService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Observed(name = "routing.find.route", contextualName = "find land route")
    public List<String> findRoute(String origin, String destination) {
        validateCountry(origin);
        validateCountry(destination);

        List<String> route = findShortestRoute(origin, destination);
        log.info("event=route_found origin={} destination={} hops={}", origin, destination, route.size() - 1);
        return route;
    }

    private void validateCountry(String cca3) {
        if (cca3 == null || !CCA3_PATTERN.matcher(cca3).matches() || !countryRepository.exists(cca3)) {
            log.info("event=route_rejected reason=country_not_found cca3={}", cca3);
            throw new CountryNotFoundException(cca3);
        }
    }

    private List<String> findShortestRoute(String origin, String destination) {
        if (origin.equals(destination)) {
            return List.of(origin);
        }

        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.remove();
            for (String neighbour : countryRepository.getNeighbours(current)) {
                if (!visited.add(neighbour)) {
                    continue;
                }

                parent.put(neighbour, current);
                if (neighbour.equals(destination)) {
                    return reconstructRoute(origin, destination, parent);
                }

                queue.add(neighbour);
            }
        }

        log.info("event=route_not_found origin={} destination={}", origin, destination);
        throw new RouteNotFoundException();
    }

    private List<String> reconstructRoute(String origin, String destination, Map<String, String> parent) {
        List<String> route = new ArrayList<>();
        String current = destination;
        while (current != null) {
            route.add(current);
            if (current.equals(origin)) {
                break;
            }
            current = parent.get(current);
        }

        java.util.Collections.reverse(route);
        return List.copyOf(route);
    }
}
