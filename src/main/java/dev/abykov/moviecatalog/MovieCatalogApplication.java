package dev.abykov.moviecatalog;

import dev.abykov.moviecatalog.infrastructure.http.HttpServerAdapter;
import dev.abykov.moviecatalog.infrastructure.http.HealthHandler;
import dev.abykov.moviecatalog.infrastructure.http.error.ExceptionMiddleware;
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

        MovieService movieService = createMovieService();

        HttpRouter router = createRouter(movieService);

        HttpServerAdapter server = createServer(
                config,
                router
        );

        Runtime.getRuntime().addShutdownHook(
                new Thread(server::stop)
        );

        server.start();
    }

    private static MovieService createMovieService() {
        MovieRepository repository = new InMemoryMovieRepository();
        MovieValidator validator = new MovieValidator();

        return new MovieService(
                repository,
                validator
        );
    }

    private static HttpRouter createRouter(
            MovieService movieService
    ) {
        MovieHandler movieHandler = new MovieHandler(movieService);
        HealthHandler healthHandler = new HealthHandler();

        HttpRouter router = new HttpRouter();

        configureRoutes(
                router,
                movieHandler,
                healthHandler
        );

        return router;
    }

    private static void configureRoutes(
            HttpRouter router,
            MovieHandler movieHandler,
            HealthHandler healthHandler
    ) {
        router.register("GET", "/health", healthHandler::handle);

        router.register("GET", "/movies", movieHandler::getAll);
        router.register("GET", "/movies/{id}", movieHandler::getById);
        router.register("POST", "/movies", movieHandler::create);
        router.register("DELETE", "/movies/{id}", movieHandler::delete);
    }

    private static HttpServerAdapter createServer(
            ApplicationConfig config,
            HttpRouter router
    ) {
        HttpServerAdapter server = new HttpServerAdapter(config.port());

        server.register("/", new ExceptionMiddleware(router));

        return server;
    }
}
