package com.lukasgal.routing.repository;

import com.lukasgal.routing.loader.CountryDataLoader;
import com.lukasgal.routing.model.Country;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CountryRepositoryTest {

    @Test
    void createsImmutableGraphAndFiltersUnknownBorders() {
        CountryDataLoader loader = mock(CountryDataLoader.class);
        when(loader.load()).thenReturn(List.of(
                new Country("CZE", List.of("AUT", "DEU", "UNKNOWN")),
                new Country("AUT", List.of("CZE")),
                new Country("DEU", List.of("CZE")),
                new Country("AUS", List.of())
        ));
        CountryRepository repository = new CountryRepository(loader);

        repository.init();

        assertThat(repository.exists("CZE")).isTrue();
        assertThat(repository.getNeighbours("CZE")).containsExactly("AUT", "DEU");
        assertThrows(UnsupportedOperationException.class, () -> repository.getNeighbours("CZE").add("ITA"));
    }

    @Test
    void returnsEmptyNeighboursForUnknownCountry() {
        CountryDataLoader loader = mock(CountryDataLoader.class);
        when(loader.load()).thenReturn(List.of(new Country("CZE", List.of("AUT"))));
        CountryRepository repository = new CountryRepository(loader);

        repository.init();

        assertThat(repository.exists("XXX")).isFalse();
        assertThat(repository.getNeighbours("XXX")).isEqualTo(Set.of());
    }

    @Test
    void createsReciprocalBordersForAsymmetricInputData() {
        CountryDataLoader loader = mock(CountryDataLoader.class);
        when(loader.load()).thenReturn(List.of(
                new Country("CZE", List.of("AUT")),
                new Country("AUT", List.of())
        ));
        CountryRepository repository = new CountryRepository(loader);

        repository.init();

        assertThat(repository.getNeighbours("CZE")).containsExactly("AUT");
        assertThat(repository.getNeighbours("AUT")).containsExactly("CZE");
    }

    @Test
    void treatsNullBordersAsEmptyList() {
        CountryDataLoader loader = mock(CountryDataLoader.class);
        when(loader.load()).thenReturn(List.of(new Country("AUS", null)));
        CountryRepository repository = new CountryRepository(loader);

        repository.init();

        assertThat(repository.exists("AUS")).isTrue();
        assertThat(repository.getNeighbours("AUS")).isEmpty();
    }
}
