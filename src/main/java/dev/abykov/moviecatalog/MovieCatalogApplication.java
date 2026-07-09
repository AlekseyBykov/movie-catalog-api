package dev.abykov.moviecatalog;

import dev.abykov.moviecatalog.adapter.in.http.HttpServerAdapter;
import dev.abykov.moviecatalog.adapter.in.http.handler.HealthHandler;
import dev.abykov.moviecatalog.adapter.in.http.handler.MovieHandler;
import dev.abykov.moviecatalog.adapter.out.persistence.InMemoryMovieRepository;
import dev.abykov.moviecatalog.application.movie.MovieService;
import dev.abykov.moviecatalog.application.movie.MovieValidator;
import dev.abykov.moviecatalog.config.ApplicationConfig;
import dev.abykov.moviecatalog.domain.movie.MovieRepository;

public class MovieCatalogApplication {

    public static void main(String[] args) {
        ApplicationConfig config = new ApplicationConfig();

        MovieRepository movieRepository = new InMemoryMovieRepository();
        MovieValidator movieValidator = new MovieValidator();

        MovieService movieService = new MovieService(
                movieRepository,
                movieValidator
        );

        HttpServerAdapter server = new HttpServerAdapter(config.port());

        HealthHandler healthHandler = new HealthHandler();
        MovieHandler movieHandler = new MovieHandler(movieService);

        server.register("/health", healthHandler);
        server.register("/movies", movieHandler);

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop)
        );

        server.start();
    }
}
