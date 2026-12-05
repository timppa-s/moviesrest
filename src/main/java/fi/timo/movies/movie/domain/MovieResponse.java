package fi.timo.movies.movie.domain;

import java.util.List;

public record MovieResponse(
    Long id,
    String name,
    int year,
    List<String> genres,
    int ageLimit,
    int rating,
    List<PersonNameRequest> actors,
    PersonNameRequest director,
    String synopsis
) {
}
