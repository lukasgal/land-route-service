package com.lukasgal.routing.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "countries")
public record CountryProperties(
        @NotBlank String source
) {
}
