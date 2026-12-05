package fi.timo.movies.movie.controller;

import fi.timo.movies.movie.domain.MovieRequest;
import fi.timo.movies.movie.domain.MovieResponse;
import fi.timo.movies.movie.domain.MovieSummaryResponse;
import fi.timo.movies.movie.domain.PersonNameRequest;
import fi.timo.movies.movie.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    private static final MovieResponse MOVIE_RESPONSE = new MovieResponse(
        12L,
        "Arrival",
        2016,
        List.of("Drama", "Sci-fi"),
        12,
        5,
        List.of(new PersonNameRequest("Amy", "Adams")),
        new PersonNameRequest("Denis", "Villeneuve"),
        "A linguist works to communicate with visitors."
    );
    private static final MovieSummaryResponse MOVIE_SUMMARY = new MovieSummaryResponse(
        List.of("Drama", "Sci-fi"),
        2016,
        "Arrival"
    );
    private static final String VALID_MOVIE_JSON = movieJson(5);
    private static final String INVALID_RATING_MOVIE_JSON = movieJson(6);

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService service;

    @Test
    void searchesMoviesByQuery() throws Exception {
        given(service.search("arrival")).willReturn(List.of(MOVIE_RESPONSE));

        mockMvc.perform(get("/api/movies/search").param("query", "arrival"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Arrival"));
    }

    @Test
    void rejectsBlankSearchQuery() throws Exception {
        mockMvc.perform(get("/api/movies/search"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request validation failed."));

        mockMvc.perform(get("/api/movies/search").param("query", ""))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request validation failed."));

        mockMvc.perform(get("/api/movies/search").param("query", "  "))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request validation failed."));

        verifyNoInteractions(service);
    }

    @Test
    void returnsMovieSummariesWithOnlyEssentialFields() throws Exception {
        given(service.findAllSummaries()).willReturn(List.of(MOVIE_SUMMARY));

        mockMvc.perform(get("/api/movies/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].genres[0]").value("Drama"))
            .andExpect(jsonPath("$[0].year").value(2016))
            .andExpect(jsonPath("$[0].name").value("Arrival"))
            .andExpect(jsonPath("$[0].synopsis").doesNotExist())
            .andExpect(jsonPath("$[0].id").doesNotExist());
    }

    @Test
    void createsMovieAndReturnsLocation() throws Exception {
        given(service.create(any(MovieRequest.class))).willReturn(MOVIE_RESPONSE);

        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_MOVIE_JSON))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "http://localhost/api/movies/12"))
            .andExpect(jsonPath("$.id").value(12))
            .andExpect(jsonPath("$.actors[0].firstName").value("Amy"));
    }

    @Test
    void rejectsRatingOutsideSupportedRange() throws Exception {
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(INVALID_RATING_MOVIE_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request validation failed."))
            .andExpect(jsonPath("$.details[0]").exists());

        verifyNoInteractions(service);
    }

    @Test
    void importsMovieArrayAndReturnsCreatedRecords() throws Exception {
        given(service.createAll(anyList())).willReturn(List.of(MOVIE_RESPONSE));

        mockMvc.perform(post("/api/movies/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[" + VALID_MOVIE_JSON + "]"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].id").value(12))
            .andExpect(jsonPath("$[0].name").value("Arrival"));
    }

    @Test
    void rejectsImportWhenAnyMovieIsInvalid() throws Exception {
        mockMvc.perform(post("/api/movies/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[" + INVALID_RATING_MOVIE_JSON + "]"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request validation failed."));

        verifyNoInteractions(service);
    }

    @Test
    void rejectsEmptyMovieImport() throws Exception {
        mockMvc.perform(post("/api/movies/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[]"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Import must contain at least one movie."));

        verifyNoInteractions(service);
    }

    private static String movieJson(int rating) {
        return """
            {
              "name": " Arrival ",
              "year": 2016,
              "genres": ["Drama", "Sci-fi"],
              "ageLimit": 12,
              "rating": %d,
              "actors": [{"firstName": "Amy", "lastName": "Adams"}],
              "director": {"firstName": "Denis", "lastName": "Villeneuve"},
              "synopsis": "A linguist works to communicate with visitors."
            }
            """.formatted(rating);
    }
}
