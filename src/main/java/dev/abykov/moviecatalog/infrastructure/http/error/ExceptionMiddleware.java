package dev.abykov.moviecatalog.infrastructure.http.error;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dev.abykov.moviecatalog.infrastructure.http.BaseHttpHandler;
import dev.abykov.moviecatalog.movie.domain.MovieValidationException;

import java.io.IOException;

public class ExceptionMiddleware
        extends BaseHttpHandler
        implements HttpHandler {

    private final HttpHandler delegate;
    private final Gson gson;

    public ExceptionMiddleware(HttpHandler delegate) {
        this.delegate = delegate;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            delegate.handle(exchange);
        } catch (MovieValidationException e) {
            sendJson(
                    exchange,
                    422,
                    gson.toJson(
                            new ErrorResponse(e.getMessage(), e.getDetails())
                    )
            );
        } catch (HttpException e) {
            sendJson(
                    exchange,
                    e.getStatus(),
                    gson.toJson(
                            new ErrorResponse(e.getMessage())
                    )
            );
        } catch (NumberFormatException e) {
            sendJson(
                    exchange,
                    400,
                    gson.toJson(
                            new ErrorResponse("Invalid numeric parameter")
                    )
            );
        } catch (Exception e) {
            sendJson(
                    exchange,
                    500,
                    gson.toJson(
                            new ErrorResponse("Internal server error")
                    )
            );
        }
    }
}
