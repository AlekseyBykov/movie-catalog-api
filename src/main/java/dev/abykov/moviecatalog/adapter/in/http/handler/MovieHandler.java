package dev.abykov.moviecatalog.adapter.in.http.handler;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import dev.abykov.moviecatalog.adapter.in.http.request.CreateMovieRequest;
import dev.abykov.moviecatalog.adapter.in.http.response.ErrorResponse;
import dev.abykov.moviecatalog.application.movie.MovieService;
import dev.abykov.moviecatalog.application.movie.MovieValidationException;
import dev.abykov.moviecatalog.domain.movie.Movie;

import java.io.IOException;
import java.util.Optional;

public class MovieHandler extends BaseHttpHandler {

    private static final String JSON_MEDIA_TYPE = "application/json";

    private final MovieService movieService;
    private final Gson gson;

    public MovieHandler(MovieService movieService) {
        this.movieService = movieService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if (method.equalsIgnoreCase("GET")) {
                handleGet(exchange);
                return;
            }

            if (method.equalsIgnoreCase("POST")) {
                handlePost(exchange);
                return;
            }

            if (method.equalsIgnoreCase("DELETE")) {
                handleDelete(exchange);
                return;
            }

            sendJson(
                    exchange,
                    405,
                    gson.toJson(new ErrorResponse(
                            "Method not allowed"
                    ))
            );
        } catch (MovieValidationException e) {
            handleValidationError(exchange, e);
        } catch (NumberFormatException e) {
            sendJson(
                    exchange,
                    400,
                    gson.toJson(new ErrorResponse(
                            "Invalid numeric parameter"
                    ))
            );
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();

        if (path.equals("/movies") && query != null) {
            handleGetByReleaseYear(exchange, query);
            return;
        }

        if (path.equals("/movies")) {
            sendJson(
                    exchange,
                    200,
                    gson.toJson(movieService.findAll())
            );
            return;
        }

        handleGetById(exchange);
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        if (!hasJsonContentType(exchange)) {
            sendJson(
                    exchange,
                    415,
                    gson.toJson(new ErrorResponse(
                            "Unsupported media type"
                    ))
            );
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

            sendJson(exchange, 201, gson.toJson(movie));
        } catch (JsonParseException e) {
            sendJson(
                    exchange,
                    400,
                    gson.toJson(new ErrorResponse(
                            "Invalid JSON"
                    ))
            );
        }
    }

    private void handleDelete(HttpExchange exchange) throws IOException {
        int id = extractMovieId(exchange);
        boolean deleted = movieService.deleteById(id);

        if (!deleted) {
            sendJson(
                    exchange,
                    404,
                    gson.toJson(new ErrorResponse("Movie not found"))
            );
            return;
        }

        sendNoContent(exchange);
    }

    private void handleGetById(HttpExchange exchange) throws IOException {
        int id = extractMovieId(exchange);

        Optional<Movie> movie = movieService.findById(id);

        if (movie.isEmpty()) {
            sendJson(
                    exchange,
                    404,
                    gson.toJson(new ErrorResponse("Movie not found"))
            );
            return;
        }

        sendJson(exchange, 200, gson.toJson(movie.get()));
    }

    private void handleGetByReleaseYear(
            HttpExchange exchange,
            String query
    ) throws IOException {
        if (!query.startsWith("year=")) {
            sendJson(
                    exchange,
                    400,
                    gson.toJson(new ErrorResponse(
                            "Invalid query parameter: year"
                    ))
            );
            return;
        }

        int releaseYear = Integer.parseInt(
                query.substring("year=".length())
        );

        sendJson(
                exchange,
                200,
                gson.toJson(
                        movieService.findByReleaseYear(releaseYear)
                )
        );
    }

    private int extractMovieId(HttpExchange exchange) {
        String path = exchange.getRequestURI().getPath();
        String idPart = path.substring("/movies/".length());

        return Integer.parseInt(idPart);
    }

    private void handleValidationError(
            HttpExchange exchange,
            MovieValidationException exception
    ) throws IOException {
        ErrorResponse response = new ErrorResponse(
                exception.getMessage(),
                exception.getDetails()
        );

        sendJson(exchange, 422, gson.toJson(response));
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
