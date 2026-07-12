package dev.abykov.moviecatalog.movie.adapter.in.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import dev.abykov.moviecatalog.infrastructure.http.BaseHttpHandler;
import dev.abykov.moviecatalog.infrastructure.http.error.ErrorResponse;
import dev.abykov.moviecatalog.infrastructure.http.error.NotFoundException;
import dev.abykov.moviecatalog.movie.application.MovieService;
import dev.abykov.moviecatalog.movie.domain.Movie;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class MovieHandler extends BaseHttpHandler {

    private static final String JSON_MEDIA_TYPE = "application/json";

    private final MovieService movieService;
    private final Gson gson;

    public MovieHandler(MovieService movieService) {
        this.movieService = movieService;
        this.gson = new Gson();
    }

    public void getAll(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();

        if (query != null) {
            getByReleaseYear(exchange, query);
            return;
        }

        sendObject(exchange, 200, movieService.findAll());
    }

    public void getById(
            HttpExchange exchange,
            Map<String, String> pathParameters
    ) throws IOException {
        int id = Integer.parseInt(pathParameters.get("id"));

        Optional<Movie> movie = movieService.findById(id);

        if (movie.isEmpty()) {
            throw new NotFoundException("Movie not found");
        }

        sendObject(exchange, 200, movie.get());
    }

    public void create(HttpExchange exchange) throws IOException {
        if (!hasJsonContentType(exchange)) {
            sendObject(exchange, 415, new ErrorResponse("Unsupported media type"));
            return;
        }

        String body = readBody(exchange);

        try {
            CreateMovieRequest request = gson.fromJson(
                    body,
                    CreateMovieRequest.class
            );

            Movie movie = movieService.create(
                    request.title(),
                    request.releaseYear()
            );

            sendObject(exchange, 200, movie);
        } catch (JsonParseException e) {
            sendObject(exchange, 400, new ErrorResponse("Invalid JSON"));
        }
    }

    public void delete(
            HttpExchange exchange,
            Map<String, String> pathParameters
    ) throws IOException {
        int id = Integer.parseInt(pathParameters.get("id"));
        boolean deleted = movieService.deleteById(id);

        if (!deleted) {
            throw new NotFoundException(
                    "Movie not found"
            );
        }

        sendNoContent(exchange);
    }

    private void getByReleaseYear(
            HttpExchange exchange,
            String query
    ) throws IOException {
        if (!query.startsWith("year=")) {
            sendObject(exchange, 200, new ErrorResponse("Invalid query parameter: year"));
            return;
        }

        int releaseYear = Integer.parseInt(
                query.substring("year=".length())
        );

        sendObject(exchange, 200, movieService.findByReleaseYear(releaseYear));
    }

    private boolean hasJsonContentType(HttpExchange exchange) {
        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        if (contentType == null) {
            return false;
        }

        String mediaType = contentType
                .split(";", 2)[0]
                .trim();

        return mediaType.equalsIgnoreCase(JSON_MEDIA_TYPE);
    }
}
