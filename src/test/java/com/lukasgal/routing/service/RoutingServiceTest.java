package com.lukasgal.routing.service;

import com.lukasgal.routing.exception.CountryNotFoundException;
import com.lukasgal.routing.exception.RouteNotFoundException;
import com.lukasgal.routing.repository.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoutingServiceTest {

    private CountryRepository countryRepository;
    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        countryRepository = mock(CountryRepository.class);
        routingService = new RoutingService(countryRepository);
    }

    @Test
    void returnsDirectNeighbourRoute() {
        givenCountries("CZE", "AUT");
        when(countryRepository.getNeighbours("CZE")).thenReturn(orderedSet("AUT"));

        List<String> route = routingService.findRoute("CZE", "AUT");

        assertThat(route).containsExactly("CZE", "AUT");
    }

    @Test
    void returnsMultipleHopShortestRoute() {
        givenCountries("CZE", "AUT", "ITA", "DEU");
        when(countryRepository.getNeighbours("CZE")).thenReturn(orderedSet("AUT", "DEU"));
        when(countryRepository.getNeighbours("AUT")).thenReturn(orderedSet("ITA"));
        when(countryRepository.getNeighbours("DEU")).thenReturn(orderedSet("ITA"));

        List<String> route = routingService.findRoute("CZE", "ITA");

        assertThat(route).containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void throwsWhenNoRouteExists() {
        givenCountries("AUS", "USA");
        when(countryRepository.getNeighbours("AUS")).thenReturn(Set.of());

        assertThatThrownBy(() -> routingService.findRoute("AUS", "USA"))
                .isInstanceOf(RouteNotFoundException.class)
                .hasMessage("No land route exists.");
    }

    @Test
    void throwsWhenCountryDoesNotExist() {
        when(countryRepository.exists("XXX")).thenReturn(false);

        assertThatThrownBy(() -> routingService.findRoute("XXX", "ITA"))
                .isInstanceOf(CountryNotFoundException.class)
                .hasMessage("Country not found: XXX");
    }

    @Test
    void returnsSingleCountryWhenOriginEqualsDestination() {
        givenCountries("CZE");

        List<String> route = routingService.findRoute("CZE", "CZE");

        assertThat(route).containsExactly("CZE");
    }

    private void givenCountries(String... countries) {
        for (String country : countries) {
            when(countryRepository.exists(country)).thenReturn(true);
        }
    }

    private Set<String> orderedSet(String... values) {
        return new LinkedHashSet<>(List.of(values));
    }
}
