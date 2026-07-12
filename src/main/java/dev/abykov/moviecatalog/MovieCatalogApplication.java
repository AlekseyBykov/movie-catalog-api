package dev.abykov.moviecatalog;

import dev.abykov.moviecatalog.infrastructure.http.HttpServerAdapter;
import dev.abykov.moviecatalog.infrastructure.http.HealthHandler;
import dev.abykov.moviecatalog.infrastructure.http.error.HttpErrorHandler;
import dev.abykov.moviecatalog.infrastructure.http.routing.HttpRouter;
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

        MovieHandler movieHandler = new MovieHandler(movieService);
        HealthHandler healthHandler = new HealthHandler();

        HttpRouter router = new HttpRouter();

        router.register("GET", "/health", healthHandler::handle);
        router.register("GET", "/movies", movieHandler::getAll);
        router.register("GET", "/movies/{id}", movieHandler::getById);
        router.register("POST", "/movies", movieHandler::create);
        router.register("DELETE", "/movies/{id}", movieHandler::delete);

        HttpErrorHandler httpErrorHandler =
                new HttpErrorHandler(router);

        HttpServerAdapter server = new HttpServerAdapter(config.port());
        server.register("/", httpErrorHandler);

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop)
        );

        server.start();
    }
}
