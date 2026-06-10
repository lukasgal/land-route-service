package com.lukasgal.routing.dto;

import java.util.List;

public record RoutingResponse(List<String> route) {

    public RoutingResponse {
        route = List.copyOf(route);
    }

    @Override
    public List<String> route() {
        return List.copyOf(route);
    }
}
