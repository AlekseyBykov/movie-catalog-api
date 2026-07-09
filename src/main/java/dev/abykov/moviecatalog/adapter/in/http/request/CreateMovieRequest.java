package dev.abykov.moviecatalog.adapter.in.http.request;

public record CreateMovieRequest(
        String title,
        int releaseYear
) {
}
