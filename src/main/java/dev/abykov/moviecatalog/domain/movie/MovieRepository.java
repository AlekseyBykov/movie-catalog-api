package dev.abykov.moviecatalog.domain.movie;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {

    Movie save(Movie movie);

    Optional<Movie> findById(int id);

    List<Movie> findAll();

    List<Movie> findByReleaseYear(int releaseYear);

    boolean deleteById(int id);
}
