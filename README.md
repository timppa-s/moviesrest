# MoviesRest

Standalone Java 17 / Spring Boot REST application. Movie records are stored in a local, file-backed H2 database at `data/movies`.

## Run

Install Java 17 or newer and Maven 3.9 or newer, then from this dire
mvn spring-boot:run

The API listens on `http://localhost:8080`. Run the test suite with:
mvn test

## Endpoints

| Method | Path | Result |
| --- | --- | --- |
| `GET` | `/api/movies` | List movies |
| `GET` | `/api/movies/search?query={text}` | Search movies case-insensitively by partial matches across their fields |
| `GET` | `/api/movies/summary` | List only each movie's genres, year, and name |
| `GET` | `/api/movies/{id}` | Get one movie |
| `POST` | `/api/movies` | Create a movie (`201 Created`) |
| `POST` | `/api/movies/import` | Import a JSON array of movies (`201 Created`) |
| `PUT` | `/api/movies/{id}` | Replace a movie |
| `DELETE` | `/api/movies/{id}` | Delete a movie (`204 No Content`) |

The search endpoint requires a non-blank `query`; missing or blank queries return `400 Bad Request`.

`POST` and `PUT` accept the supplied movie shape. The response includes the generated `id`:

```json
{
  "name": "Arrival",
  "year": 2016,
  "genres": ["Drama", "Sci-fi"],
  "ageLimit": 12,
  "rating": 5,
  "actors": [{"firstName": "Amy", "lastName": "Adams"}],
  "director": {"firstName": "Denis", "lastName": "Villeneuve"},
  "synopsis": "A linguist works to communicate with visitors."
}
```

```Example:

curl.exe -i -X POST http://localhost:8080/api/movies ^
  -H "Content-Type: application/json" ^
  --data-raw "{\"name\":\"Arrival\",\"year\":2016,\"genres\":[\"Drama\",\"Sci-fi\"],\"ageLimit\":12,\"rating\":5,\"actors\":[{\"firstName\":\"Amy\",\"lastName\":\"Adams\"}],\"director\":{\"firstName\":\"Denis\",\"lastName\":\"Villeneuve\"},\"synopsis\":\"A linguist works to communicate with visitors.\"}"
```

The import endpoint accepts the same shape as a JSON array, appends the movies, and validates the entire array before saving. Imports are transactional: an invalid record rejects the whole request. For example, from PowerShell:

curl.exe -X POST http://localhost:8080/api/movies/import `
  -H "Content-Type: application/json" `
  --data-binary "@C:\Users\timo.salmi\Downloads\movies-compact (1).json"

`rating` must be between 0 and 5, `year` must be 1888 or later, and person names, genres, and synopsis are required. The database is created and updated automatically on startup; keep the `data` directory to preserve local records.
