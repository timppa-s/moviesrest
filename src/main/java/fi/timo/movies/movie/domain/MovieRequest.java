package fi.timo.movies.movie.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MovieRequest(
    @NotBlank String name,
    @Min(1888) int year,
    @NotEmpty List<@NotBlank String> genres,
    @Min(0) int ageLimit,
    @Min(0) @Max(5) int rating,
    @NotEmpty List<@NotNull @Valid PersonNameRequest> actors,
    @NotNull @Valid PersonNameRequest director,
    @NotBlank String synopsis
) {
}
