package com.lukasgal.routing.controller;

import com.lukasgal.routing.LandRouteServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = LandRouteServiceApplication.class)
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class RoutingControllerIntegrationTest {

    private final MockMvc mockMvc;

    RoutingControllerIntegrationTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void returnsRouteForCzechiaToItaly() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void returnsBadRequestForInvalidOrigin() throws Exception {
        mockMvc.perform(get("/routing/XXX/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Country not found: XXX"));
    }

    @Test
    void returnsBadRequestForInvalidDestination() throws Exception {
        mockMvc.perform(get("/routing/CZE/XXX"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Country not found: XXX"));
    }

    @Test
    void returnsBadRequestWhenNoRouteExists() throws Exception {
        mockMvc.perform(get("/routing/AUS/USA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("No land route exists."));
    }

    @Test
    void returnsBadRequestForMalformedCountryCode() throws Exception {
        mockMvc.perform(get("/routing/cze/ITA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("origin must be a valid CCA3 code")));
    }

    @Test
    void exposesOpenApiSpecification() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Land Route Service API"))
                .andExpect(jsonPath("$.paths./routing/{origin}/{destination}").exists());
    }

    @Test
    void exposesObservedRoutingMetric() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/metrics/routing.find.route"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("routing.find.route"));
    }
}
