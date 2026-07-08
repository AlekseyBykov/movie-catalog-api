package dev.abykov.moviecatalog.adapter.in.http.handler;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public class HealthHandler extends BaseHttpHandler {

    private static final String RESPONSE = """
            {"status":"UP"}
            """;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        sendJson(exchange, 200, RESPONSE);
    }
}
