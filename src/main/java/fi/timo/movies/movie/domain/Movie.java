package fi.timo.movies.movie.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "release_year", nullable = false)
    private int year;

    @ElementCollection
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_id"))
    @OrderColumn(name = "genre_order")
    @Column(name = "genre", nullable = false)
    private List<String> genres = new ArrayList<>();

    @Column(name = "age_limit", nullable = false)
    private int ageLimit;

    @Column(nullable = false)
    private int rating;

    @ElementCollection
    @CollectionTable(name = "movie_actors", joinColumns = @JoinColumn(name = "movie_id"))
    @AttributeOverrides({
        @AttributeOverride(name = "firstName", column = @Column(name = "first_name", nullable = false)),
        @AttributeOverride(name = "lastName", column = @Column(name = "last_name", nullable = false))
    })
    @OrderColumn(name = "actor_order")
    private List<PersonName> actors = new ArrayList<>();

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "firstName", column = @Column(name = "director_first_name", nullable = false)),
        @AttributeOverride(name = "lastName", column = @Column(name = "director_last_name", nullable = false))
    })
    private PersonName director;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String synopsis;

    protected Movie() {
    }

    public Movie(
        String name,
        int year,
        List<String> genres,
        int ageLimit,
        int rating,
        List<PersonName> actors,
        PersonName director,
        String synopsis
    ) {
        this.name = name;
        this.year = year;
        this.genres = new ArrayList<>(genres);
        this.ageLimit = ageLimit;
        this.rating = rating;
        this.actors = new ArrayList<>(actors);
        this.director = director;
        this.synopsis = synopsis;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getYear() {
        return year;
    }

    public List<String> getGenres() {
        return genres;
    }

    public int getAgeLimit() {
        return ageLimit;
    }

    public int getRating() {
        return rating;
    }

    public List<PersonName> getActors() {
        return actors;
    }

    public PersonName getDirector() {
        return director;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void update(
        String name,
        int year,
        List<String> genres,
        int ageLimit,
        int rating,
        List<PersonName> actors,
        PersonName director,
        String synopsis
    ) {
        this.name = name;
        this.year = year;
        this.genres = new ArrayList<>(genres);
        this.ageLimit = ageLimit;
        this.rating = rating;
        this.actors = new ArrayList<>(actors);
        this.director = director;
        this.synopsis = synopsis;
    }
}
