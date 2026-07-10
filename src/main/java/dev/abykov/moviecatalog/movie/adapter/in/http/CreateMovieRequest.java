package dev.abykov.moviecatalog.movie.adapter.in.http;

public record CreateMovieRequest(
        String title,
        int releaseYear
) {
}
