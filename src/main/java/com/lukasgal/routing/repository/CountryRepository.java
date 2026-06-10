package com.lukasgal.routing.repository;

import com.lukasgal.routing.loader.CountryDataLoader;
import com.lukasgal.routing.model.Country;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * Repository for storing country data and their borders as an immutable graph.
 * It loads country data on initialization and builds a graph of valid borders,
 * filtering out any unknown or invalid neighbors.
 */
@Repository
public class CountryRepository {

    private static final Logger log = LoggerFactory.getLogger(CountryRepository.class);

    private final CountryDataLoader countryDataLoader;
    private Map<String, Set<String>> graph;

    public CountryRepository(CountryDataLoader countryDataLoader) {
        this.countryDataLoader = countryDataLoader;
    }

    @PostConstruct
    public void init() {
        List<Country> countries = countryDataLoader.load();
        Set<String> countryCodes = countries.stream()
                .map(Country::cca3)
                .filter(code -> code != null && !code.isBlank())
                .collect(Collectors.toUnmodifiableSet());

        Map<String, Set<String>> mutableGraph = new LinkedHashMap<>();
        for (Country country : countries) {
            if (country.cca3() == null || country.cca3().isBlank()) {
                continue;
            }

            mutableGraph.put(country.cca3(), new LinkedHashSet<>());
        }

        for (Country country : countries) {
            String countryCode = country.cca3();
            if (countryCode == null || countryCode.isBlank()) {
                continue;
            }

            for (String border : country.borders()) {
                if (countryCodes.contains(border)) {
                    mutableGraph.get(countryCode).add(border);
                    mutableGraph.get(border).add(countryCode);
                }
            }
        }

        Map<String, Set<String>> immutableGraph = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> entry : mutableGraph.entrySet()) {
            immutableGraph.put(entry.getKey(), Collections.unmodifiableSet(entry.getValue()));
        }

        this.graph = Collections.unmodifiableMap(immutableGraph);

        long edges = graph.values().stream().mapToLong(Set::size).sum();
        log.info("event=country_graph_created countries={} directed_edges={}", graph.size(), edges);
    }

    public boolean exists(String cca3) {
        return graph.containsKey(cca3);
    }

    public Set<String> getNeighbours(String cca3) {
        return graph.getOrDefault(cca3, Set.of());
    }
}
