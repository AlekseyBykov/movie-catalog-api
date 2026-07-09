package dev.abykov.moviecatalog;

import dev.abykov.moviecatalog.adapter.in.http.HttpServerAdapter;
import dev.abykov.moviecatalog.adapter.in.http.handler.HealthHandler;
import dev.abykov.moviecatalog.config.ApplicationConfig;

public class MovieCatalogApplication {

    public static void main(String[] args) {
        ApplicationConfig config = new ApplicationConfig();

        HttpServerAdapter server = new HttpServerAdapter(config.port());
        HealthHandler healthHandler = new HealthHandler();

        server.register("/health", healthHandler);

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop)
        );

        server.start();
    }
}
