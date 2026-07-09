package dev.abykov.moviecatalog.adapter.in.http.response;

import java.util.List;

public record ErrorResponse(
        String error,
        List<String> details
) {
    public ErrorResponse(String error) {
        this(error, null);
    }
}
