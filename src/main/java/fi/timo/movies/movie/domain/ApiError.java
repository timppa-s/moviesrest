package fi.timo.movies.movie.domain;

import java.util.List;

public record ApiError(String message, List<String> details) {
}
