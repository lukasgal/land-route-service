package com.lukasgal.routing.loader;

import com.lukasgal.routing.model.Country;
import com.lukasgal.routing.config.CountryProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Implementation of CountryDataLoader that loads country data from a JSON file on the classpath.
 */
@Component
public class ClasspathCountryDataLoader implements CountryDataLoader {

    private static final TypeReference<List<Country>> COUNTRY_LIST_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;
    private final CountryProperties properties;

    public ClasspathCountryDataLoader(
            ObjectMapper objectMapper,
            ResourceLoader resourceLoader,
            CountryProperties properties
    ) {
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
        this.properties = properties;
    }

    @Override
    public List<Country> load() {
        Resource resource = resourceLoader.getResource(properties.source());
        try (var inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, COUNTRY_LIST_TYPE);
        } catch (IOException ex) {
            throw new CountryDataLoadException("Failed to load country data from " + properties.source(), ex);
        }
    }
}
