package dev.abykov.moviecatalog.config;

public class ApplicationConfig {

    private static final int DEFAULT_PORT = 8080;
    private static final String PORT_ENV = "PORT";

    public int port() {
        String value = System.getenv(PORT_ENV);

        if (value == null || value.isBlank()) {
            return DEFAULT_PORT;
        }

        return Integer.parseInt(value);
    }
}
