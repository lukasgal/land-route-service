package com.lukasgal.routing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI landRouteOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Land Route Service API")
                        .version("1.0.0")
                        .description("Calculates shortest land routes between countries identified by CCA3 codes."));
    }
}
