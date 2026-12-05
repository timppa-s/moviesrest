package fi.timo.movies.movie.exceptions;

public class InvalidMovieImportException extends RuntimeException {
    public InvalidMovieImportException(String message) {
        super(message);
    }
}
