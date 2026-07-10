package dev.abykov.moviecatalog;

import dev.abykov.moviecatalog.infrastructure.http.HttpServerAdapter;
import dev.abykov.moviecatalog.infrastructure.http.HealthHandler;
import dev.abykov.moviecatalog.movie.adapter.in.http.MovieHandler;
import dev.abykov.moviecatalog.movie.adapter.out.persistence.InMemoryMovieRepository;
import dev.abykov.moviecatalog.movie.application.MovieService;
import dev.abykov.moviecatalog.movie.domain.MovieValidator;
import dev.abykov.moviecatalog.config.ApplicationConfig;
import dev.abykov.moviecatalog.movie.application.MovieRepository;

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
