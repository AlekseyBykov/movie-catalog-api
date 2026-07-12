package dev.abykov.moviecatalog.infrastructure.http.routing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Route {

    private final String method;
    private final String pathPattern;
    private final RouteHandler handler;

    public Route(
            String method,
            String pathPattern,
            RouteHandler handler
    ) {
        this.method = method;
        this.pathPattern = pathPattern;
        this.handler = handler;
    }

    public boolean matchesMethod(String requestMethod) {
        return method.equalsIgnoreCase(requestMethod);
    }

    public Optional<Map<String, String>> matchPath(String requestPath) {
        String[] patternSegments = splitPath(pathPattern);
        String[] requestSegments = splitPath(requestPath);

        if (patternSegments.length != requestSegments.length) {
            return Optional.empty();
        }

        Map<String, String> pathParameters = new HashMap<>();

        for (int i = 0; i < patternSegments.length; i++) {
            String patternSegment = patternSegments[i];
            String requestSegment = requestSegments[i];

            if (isPathParameter(patternSegment)) {
                String parameterName = patternSegment.substring(
                        1,
                        patternSegment.length() - 1
                );
                pathParameters.put(parameterName, requestSegment);
                continue;
            }

            if (!patternSegment.equals(requestSegment)) {
                return Optional.empty();
            }
        }

        return Optional.of(pathParameters);
    }

    public RouteHandler getHandler() {
        return handler;
    }

    private String[] splitPath(String path) {
        return path.substring(1).split("/");
    }

    private boolean isPathParameter(String segment) {
        return segment.startsWith("{")
               && segment.endsWith("}");
    }
}
