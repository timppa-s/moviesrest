package fi.timo.movies.movie.service;

import fi.timo.movies.movie.domain.Movie;
import fi.timo.movies.movie.domain.MovieSummaryResponse;
import fi.timo.movies.movie.domain.PersonName;
import fi.timo.movies.movie.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MovieServiceTest {
    private final MovieRepository repository = mock(MovieRepository.class);
    private final MovieService service = new MovieService(repository);

    @Test
    void searchesCaseInsensitivelyAcrossMovieFields() {
        Movie movie = new Movie(
            "Arrival",
            2016,
            List.of("Drama", "Sci-fi"),
            12,
            5,
            List.of(new PersonName("Amy", "Adams")),
            new PersonName("Denis", "Villeneuve"),
            "A linguist works to communicate with visitors."
        );
        ReflectionTestUtils.setField(movie, "id", 42L);
        when(repository.findAll()).thenReturn(List.of(movie));

        for (String query : List.of(
            "rri",
            "SCI-FI",
            "AMY AD",
            "villeneuve",
            "201",
            "12",
            "5",
            "linguist",
            "42"
        )) {
            assertEquals(List.of("Arrival"), service.search(query).stream().map(result -> result.name()).toList());
        }

        assertTrue(service.search("no match").isEmpty());
    }

    @Test
    void summarizesMoviesWithGenresYearAndName() {
        Movie movie = new Movie(
            "Arrival",
            2016,
            List.of("Drama", "Sci-fi"),
            12,
            5,
            List.of(new PersonName("Amy", "Adams")),
            new PersonName("Denis", "Villeneuve"),
            "A linguist works to communicate with visitors."
        );
        when(repository.findAll()).thenReturn(List.of(movie));

        MovieSummaryResponse summary = service.findAllSummaries().get(0);

        assertEquals(List.of("Drama", "Sci-fi"), summary.genres());
        assertEquals(2016, summary.year());
        assertEquals("Arrival", summary.name());
    }
}
