package fi.timo.movies.movie.domain;

import jakarta.validation.constraints.NotBlank;

public record PersonNameRequest(
    @NotBlank String firstName,
    @NotBlank String lastName
) {
}
