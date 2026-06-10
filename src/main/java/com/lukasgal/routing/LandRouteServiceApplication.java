package com.lukasgal.routing;

import com.lukasgal.routing.config.CountryProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CountryProperties.class)
public class LandRouteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LandRouteServiceApplication.class, args);
    }
}
