package fi.timo.movies.movie.repository;

import fi.timo.movies.movie.domain.Movie;
import fi.timo.movies.movie.domain.PersonName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class MovieRepositoryTest {
    @Autowired
    private MovieRepository repository;

    @Test
    void persistsMovieAndItsNestedCollections() {
        Movie saved = repository.saveAndFlush(new Movie(
            "Arrival",
            2016,
            List.of("Drama", "Sci-fi"),
            12,
            5,
            List.of(new PersonName("Amy", "Adams")),
            new PersonName("Denis", "Villeneuve"),
            "A linguist works to communicate with visitors."
        ));

        Movie loaded = repository.findById(saved.getId()).orElseThrow();

        assertNotNull(loaded.getId());
        assertEquals(List.of("Drama", "Sci-fi"), loaded.getGenres());
        assertEquals("Amy", loaded.getActors().get(0).getFirstName());
        assertEquals("Villeneuve", loaded.getDirector().getLastName());
    }
}
