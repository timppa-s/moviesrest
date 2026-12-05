package fi.timo.movies.movie.service;

import fi.timo.movies.movie.domain.Movie;
import fi.timo.movies.movie.domain.MovieRequest;
import fi.timo.movies.movie.domain.MovieResponse;
import fi.timo.movies.movie.domain.MovieSummaryResponse;
import fi.timo.movies.movie.domain.PersonName;
import fi.timo.movies.movie.domain.PersonNameRequest;
import fi.timo.movies.movie.exceptions.MovieNotFoundException;
import fi.timo.movies.movie.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class MovieService {
    private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> findAll() {
        return repository.findAll().stream().map(MovieService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> search(String query) {
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
            .filter(movie -> matchesSearch(movie, normalizedQuery))
            .map(MovieService::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieSummaryResponse> findAllSummaries() {
        return repository.findAll().stream()
            .map(MovieService::toSummaryResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public MovieResponse findById(Long id) {
        return toResponse(findMovie(id));
    }

    public MovieResponse create(MovieRequest request) {
        return toResponse(repository.save(toMovie(request)));
    }

    public List<MovieResponse> createAll(List<MovieRequest> requests) {
        return repository.saveAll(requests.stream().map(MovieService::toMovie).toList())
            .stream()
            .map(MovieService::toResponse)
            .toList();
    }

    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = findMovie(id);
        Movie updated = toMovie(request);
        movie.update(
            updated.getName(),
            updated.getYear(),
            updated.getGenres(),
            updated.getAgeLimit(),
            updated.getRating(),
            updated.getActors(),
            updated.getDirector(),
            updated.getSynopsis()
        );
        return toResponse(repository.save(movie));
    }

    public void delete(Long id) {
        repository.delete(findMovie(id));
    }

    private Movie findMovie(Long id) {
        return repository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
    }

    private static Movie toMovie(MovieRequest request) {
        List<String> genres = request.genres().stream().map(String::trim).toList();
        List<PersonName> actors = request.actors().stream()
            .map(actor -> new PersonName(actor.firstName().trim(), actor.lastName().trim()))
            .toList();
        PersonName director = new PersonName(
            request.director().firstName().trim(),
            request.director().lastName().trim()
        );

        return new Movie(
            request.name().trim(),
            request.year(),
            genres,
            request.ageLimit(),
            request.rating(),
            actors,
            director,
            request.synopsis().trim()
        );
    }

    private static MovieResponse toResponse(Movie movie) {
        List<PersonNameRequest> actors = movie.getActors().stream()
            .map(person -> new PersonNameRequest(person.getFirstName(), person.getLastName()))
            .toList();
        PersonName director = movie.getDirector();

        return new MovieResponse(
            movie.getId(),
            movie.getName(),
            movie.getYear(),
            List.copyOf(movie.getGenres()),
            movie.getAgeLimit(),
            movie.getRating(),
            actors,
            new PersonNameRequest(director.getFirstName(), director.getLastName()),
            movie.getSynopsis()
        );
    }

    private static MovieSummaryResponse toSummaryResponse(Movie movie) {
        return new MovieSummaryResponse(
            List.copyOf(movie.getGenres()),
            movie.getYear(),
            movie.getName()
        );
    }

    private static boolean matchesSearch(Movie movie, String query) {
        return (movie.getId() != null && containsIgnoreCase(movie.getId().toString(), query))
            || containsIgnoreCase(movie.getName(), query)
            || containsIgnoreCase(Integer.toString(movie.getYear()), query)
            || movie.getGenres().stream().anyMatch(genre -> containsIgnoreCase(genre, query))
            || containsIgnoreCase(Integer.toString(movie.getAgeLimit()), query)
            || containsIgnoreCase(Integer.toString(movie.getRating()), query)
            || movie.getActors().stream().anyMatch(actor -> matchesPerson(actor, query))
            || matchesPerson(movie.getDirector(), query)
            || containsIgnoreCase(movie.getSynopsis(), query);
    }

    private static boolean matchesPerson(PersonName person, String query) {
        return containsIgnoreCase(person.getFirstName(), query)
            || containsIgnoreCase(person.getLastName(), query)
            || containsIgnoreCase(person.getFirstName() + " " + person.getLastName(), query);
    }

    private static boolean containsIgnoreCase(String value, String normalizedQuery) {
        return value.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }
}
