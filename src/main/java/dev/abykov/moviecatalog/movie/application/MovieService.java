package dev.abykov.moviecatalog.movie.application;

import dev.abykov.moviecatalog.movie.domain.Movie;
import dev.abykov.moviecatalog.movie.domain.MovieValidationException;
import dev.abykov.moviecatalog.movie.domain.MovieValidator;

import java.util.List;
import java.util.Optional;

public class MovieService {

    private final MovieRepository repository;
    private final MovieValidator validator;

    public MovieService(
            MovieRepository repository,
            MovieValidator validator
    ) {
        this.repository = repository;
        this.validator = validator;
    }

    public Movie create(String title, int releaseYear) {
        List<String> validationErrors = validator.validate(
                title,
                releaseYear
        );

        if (!validationErrors.isEmpty()) {
            throw new MovieValidationException(validationErrors);
        }

        Movie movie = new Movie(
                0,
                title,
                releaseYear
        );

        return repository.save(movie);
    }

    public List<Movie> findAll() {
        return repository.findAll();
    }

    public List<Movie> findByReleaseYear(int releaseYear) {
        return repository.findByReleaseYear(releaseYear);
    }

    public Optional<Movie> findById(int id) {
        return repository.findById(id);
    }

    public boolean deleteById(int id) {
        return repository.deleteById(id);
    }
}
