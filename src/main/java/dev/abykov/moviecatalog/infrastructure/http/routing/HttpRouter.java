package dev.abykov.moviecatalog.infrastructure.http.routing;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HttpRouter implements HttpHandler {

    private final List<Route> routes = new ArrayList<>();

    public void register(
            String method,
            String pathPattern,
            RouteHandler handler
    ) {
        routes.add(
                new Route(
                        method,
                        pathPattern,
                        handler
                )
        );
    }

    public void register(
            String method,
            String pathPattern,
            SimpleRouteHandler handler
    ) {
        register(
                method,
                pathPattern,
                (exchange, pathParameters) -> handler.handle(exchange)
        );
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestMethod = exchange.getRequestMethod();
        String requestPath = exchange.getRequestURI().getPath();

        for (Route route : routes) {
            if (!route.matchesMethod(requestMethod)) {
                continue;
            }

            Optional<Map<String, String>> pathParameters = route.matchPath(requestPath);

            if (pathParameters.isPresent()) {
                RouteHandler handler = route.getHandler();

                handler.handle(exchange, pathParameters.get());

                return;
            }
        }

        exchange.sendResponseHeaders(404, -1);
    }
}
