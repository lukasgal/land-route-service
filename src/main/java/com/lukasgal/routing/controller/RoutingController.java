package com.lukasgal.routing.controller;

import com.lukasgal.routing.dto.ErrorResponse;
import com.lukasgal.routing.dto.RoutingResponse;
import com.lukasgal.routing.service.RoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/routing")
public class RoutingController {

    private static final Logger log = LoggerFactory.getLogger(RoutingController.class);
    private static final String ROUTE_EXAMPLE = "{\"route\":[\"CZE\",\"AUT\",\"ITA\"]}";
    private static final String ERROR_EXAMPLE = "{\"timestamp\":\"2026-06-09T12:00:00Z\",\"status\":400,"
            + "\"error\":\"Bad Request\",\"message\":\"No land route exists.\"}";

    private final RoutingService routingService;

    public RoutingController(RoutingService routingService) {
        this.routingService = routingService;
    }

    @Operation(
            summary = "Find the shortest land route between two countries",
            description = "Returns one valid shortest route using country land borders. Countries are identified by CCA3 codes."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Route found",
                    content = @Content(
                            schema = @Schema(implementation = RoutingResponse.class),
                            examples = @ExampleObject(value = ROUTE_EXAMPLE)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid country code or no land route exists",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(value = ERROR_EXAMPLE)
                    )
            )
    })
    @GetMapping("/{origin}/{destination}")
    public RoutingResponse route(
            @Parameter(description = "Origin country CCA3 code", example = "CZE", required = true)
            @PathVariable
            @Pattern(regexp = "[A-Z]{3}", message = "origin must be a valid CCA3 code")
            String origin,
            @Parameter(description = "Destination country CCA3 code", example = "ITA", required = true)
            @PathVariable
            @Pattern(regexp = "[A-Z]{3}", message = "destination must be a valid CCA3 code")
            String destination
    ) {
        log.info("event=route_request_received origin={} destination={}", origin, destination);
        return new RoutingResponse(routingService.findRoute(origin, destination));
    }
}
