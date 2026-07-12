package dev.abykov.moviecatalog.infrastructure.http;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public abstract class BaseHttpHandler {

    private static final String JSON_CONTENT_TYPE =
            "application/json; charset=UTF-8";

    private final Gson gson = new Gson();

    protected String readBody(HttpExchange exchange) throws IOException {
        return new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );
    }

    protected void sendJson(
            HttpExchange exchange,
            int status,
            String json
    ) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                JSON_CONTENT_TYPE
        );
        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    protected void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set(
                "Content-Type",
                JSON_CONTENT_TYPE
        );
        exchange.sendResponseHeaders(204, -1);
    }

    protected void sendObject(
            HttpExchange exchange,
            int status,
            Object body
    ) throws IOException {
        sendJson(exchange, status, gson.toJson(body));
    }
}
