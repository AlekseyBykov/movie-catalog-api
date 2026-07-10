package dev.abykov.moviecatalog.movie.domain;

import java.util.List;

public class MovieValidationException extends RuntimeException {

    private final List<String> details;

    public MovieValidationException(List<String> details) {
        super("Movie validation failed");
        this.details = List.copyOf(details);
    }

    public List<String> getDetails() {
        return details;
    }
}
