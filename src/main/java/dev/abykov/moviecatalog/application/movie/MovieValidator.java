package dev.abykov.moviecatalog.application.movie;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class MovieValidator {

    private static final int MIN_RELEASE_YEAR = 1888;
    private static final int MAX_TITLE_LENGTH = 100;

    public List<String> validate(String title, int releaseYear) {
        List<String> errors = new ArrayList<>();

        if (title == null || title.isBlank()) {
            errors.add("Title must not be blank");
        } else if (title.length() > MAX_TITLE_LENGTH) {
            errors.add("Title must not exceed 100 characters");
        }

        if (releaseYear < MIN_RELEASE_YEAR) {
            errors.add("Release year must not be earlier than 1888");
        } else if (releaseYear > Year.now().getValue() + 1) {
            errors.add("Release year must not be later than next year");
        }

        return errors;
    }
}
