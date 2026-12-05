package fi.timo.movies.movie.domain;

import java.util.List;

public record MovieSummaryResponse(
    List<String> genres,
    int year,
    String name
) {
}
