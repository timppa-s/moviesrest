package fi.timo.movies.movie.controller;

import fi.timo.movies.movie.domain.MovieRequest;
import fi.timo.movies.movie.domain.MovieResponse;
import fi.timo.movies.movie.domain.MovieSummaryResponse;
import fi.timo.movies.movie.exceptions.InvalidMovieImportException;
import fi.timo.movies.movie.service.MovieService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovieResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/search")
    public List<MovieResponse> search(@RequestParam(required = false) @NotBlank String query) {
        return service.search(query);
    }

    @GetMapping("/summary")
    public List<MovieSummaryResponse> findAllSummaries() {
        return service.findAllSummaries();
    }

    @GetMapping("/{id}")
    public MovieResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        MovieResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/import")
    public ResponseEntity<List<MovieResponse>> importMovies(
        @Valid @RequestBody List<@Valid MovieRequest> requests
    ) {
        if (requests.isEmpty()) {
            throw new InvalidMovieImportException("Import must contain at least one movie.");
        }
        if (requests.stream().anyMatch(request -> request == null)) {
            throw new InvalidMovieImportException("Every item in the import must be a movie object.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAll(requests));
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
