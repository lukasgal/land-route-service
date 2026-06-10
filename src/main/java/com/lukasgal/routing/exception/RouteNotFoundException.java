package com.lukasgal.routing.exception;

public class RouteNotFoundException extends RuntimeException {

    public RouteNotFoundException() {
        super("No land route exists.");
    }
}
