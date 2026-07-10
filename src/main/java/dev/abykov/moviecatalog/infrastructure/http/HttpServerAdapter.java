package dev.abykov.moviecatalog.infrastructure.http;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class HttpServerAdapter {

    private final HttpServer server;

    public HttpServerAdapter(int port) {
        try {
            server = HttpServer.create(
                    new InetSocketAddress(port),
                    0
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to create HTTP server",
                    e
            );
        }
    }

    public void register(String path, HttpHandler handler) {
        server.createContext(path, handler);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }
}
