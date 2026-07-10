package dev.abykov.moviecatalog.movie.domain;

public record Movie(
        int id,
        String title,
        int releaseYear
) {
}
