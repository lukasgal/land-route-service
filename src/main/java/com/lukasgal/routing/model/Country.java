package com.lukasgal.routing.model;

import java.util.List;

public record Country(
        String cca3,
        List<String> borders
) {

    public Country {
        borders = borders == null ? List.of() : List.copyOf(borders);
    }

    @Override
    public List<String> borders() {
        return List.copyOf(borders);
    }
}
