package dev.abykov.moviecatalog.infrastructure.http.routing;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

@FunctionalInterface
public interface SimpleRouteHandler {

    void handle(HttpExchange exchange) throws IOException;
}
