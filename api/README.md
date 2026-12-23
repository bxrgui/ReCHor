# ReCHor REST API

A minimal HTTP/JSON layer over the ReCHor routing code (`Router`, `JourneyExtractor`, `StopIndex`
and the iCalendar and GeoJSON converters). It uses only `com.sun.net.httpserver`, which ships with
the JDK, and serves each request on a virtual thread.

## Endpoints

| Method | Route | Description |
|---|---|---|
| GET | `/api/health` | Checks that the server responds |
| GET | `/api/stops/autocomplete?q=...&max=...` | Stop name completion (`max` defaults to 20) |
| GET | `/api/journeys?from=...&to=...&date=YYYY-MM-DD&time=HH:mm` | Optimal journeys; `time` is optional and keeps only those leaving at or after it |
| GET | `/api/journeys/{id}/ical` | The journey as an iCalendar event |
| GET | `/api/journeys/{id}/geojson` | The journey's path as GeoJSON |

Errors are returned as `{"error": "..."}` with status 400 (missing or invalid parameter, unknown
stop), 404 (no timetable for that date, unknown journey) or 405.

Journey identifiers live in memory only: they come from a previous search on the same server, which
remembers the 10,000 most recently used journeys and the 8 most recently used destination profiles.

CORS is open to every origin. Restrict it in `CorsFilter.java` before exposing the server publicly.

## Run

With Docker, from the project root:

```bash
docker build -t rechor .
docker run -p 8081:8081 rechor
```

Without Docker (macOS or Linux; on Windows, use `;` instead of `:` as path separator):

```bash
mvn compile dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib
javac -d target/api-classes --release 21 \
    --module-path target/classes:target/lib --add-modules ReCHor,jdk.httpserver \
    $(find api -name "*.java")
java --module-path target/classes:target/lib --add-modules ReCHor,jdk.httpserver \
    -cp target/api-classes:target/classes ch.epfl.rechor.api.ApiServer 8081
```

The port can also be set with the `PORT` environment variable; it defaults to 8081.

The API is compiled outside the `ReCHor` module, so the desktop code does not depend on it. The
JavaFX jars must still be on the module path, because the `ReCHor` module requires them.

## Example

```bash
curl "http://localhost:8081/api/journeys?from=Lausanne&to=Z%C3%BCrich%20HB&date=2025-05-20&time=08:00"
```
