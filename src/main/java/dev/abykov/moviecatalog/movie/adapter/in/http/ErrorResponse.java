package dev.abykov.moviecatalog.movie.adapter.in.http;

import java.util.List;

public record ErrorResponse(
        String error,
        List<String> details
) {
    public ErrorResponse(String error) {
        this(error, null);
    }
}
