# ReCHor: Swiss public transport route planner

[![Build & Test](https://github.com/bxrgui/ReCHor/actions/workflows/build.yml/badge.svg)](https://github.com/bxrgui/ReCHor/actions/workflows/build.yml)

ReCHor finds **every Pareto-optimal journey** between two Swiss stops on a given day, weighing three
criteria at once: leave as late as possible, arrive as early as possible, change as little as
possible. A journey is kept only if no other one is at least as good on all three. It runs entirely offline on the real
Swiss timetable (33,377 stations, about 2.7 million connections per day), in plain Java 21 with a
JavaFX interface and a small REST API.

![EPFL to Gruyères, 4 changes](docs/screenshot-light.png)

## How it works

**Routing.** [`Router`](src/ch/epfl/rechor/journey/Router.java) implements the *Connection Scan
Algorithm* in its profile variant. It scans the day's connections once, from the last departure to
the first, and keeps a Pareto front per station and per trip. For each connection there are three
ways to go on: walk to the destination, stay on board, or change vehicle. A single scan answers the
query from *every* station to the destination, at *every* departure time.

**Pareto fronts in 64 bits.** A journey candidate (departure, arrival, changes, and the first
connection to take) is packed into one `long`
([`PackedCriteria`](src/ch/epfl/rechor/journey/PackedCriteria.java)). A Zürich HB query holds over
1.1 million of them in plain `long[]` arrays, with no object per candidate.

**Memory-mapped timetable.** The timetable is stored as flat binary files, mapped into memory and
read in place through typed views
([`timetable/mapped`](src/ch/epfl/rechor/timetable/mapped)), so only the string table is loaded up front.

**Journey reconstruction.** [`JourneyExtractor`](src/ch/epfl/rechor/journey/JourneyExtractor.java)
turns a candidate back into a full itinerary by following, at each change, the candidate with the
same final arrival time and one change fewer.

```
timetable/*.bin ──► FileTimeTable ──► Router ──► Profile ──► JourneyExtractor ──► JavaFX interface
                    (memory-mapped)   (one scan)  (Pareto                     ├──► REST API
                                                   fronts)                    └──► iCalendar, GeoJSON
```

## Correctness and performance

The router is tested on the real timetable, not only on toy data
([`RouterTest`](test/ch/epfl/rechor/journey/RouterTest.java)):

- earliest arrivals are compared with an independent forward scan that knows nothing about Pareto fronts;
- every reconstructed journey must match the departure, arrival and number of changes of its candidate;
- no front may contain a dominated candidate.

Two changes made the router faster without altering its results: walking times to the destination
are computed once instead of being searched for at each connection, and new candidates are inserted
in place instead of re-sorting the whole front.

| Destination | Before | After |
|---|---|---|
| Zürich HB | 10.2 s | 2.9 s |
| Lausanne | 5.2 s | 2.7 s |
| Gruyères | 2.9 s | 2.0 s |

<sub>Full-network profile for 20 May 2025. Median over several series, each taking the best of 3 runs, OpenJDK 21 on a 2-core cloud VM.</sub>

## Run it

Requires JDK 21 and Maven. Run the commands from the project root.

```bash
mvn compile javafx:run   # desktop app
mvn test                 # test suite
```

The timetable in this repository covers **19 to 25 May 2025**. The app starts on a date in that week.
The embedded map needs an internet connection; everything else works offline.

### REST API

```bash
docker build -t rechor . && docker run -p 8081:8081 rechor
curl "http://localhost:8081/api/journeys?from=Lausanne&to=Lugano&date=2025-05-20&time=08:00"
```

Stop autocompletion, iCalendar and GeoJSON export are described in [api/README.md](api/README.md).

## Known limitations

- The first search towards a new destination briefly freezes the desktop interface, because the
  profile is computed on the JavaFX thread. Later searches to the same destination are cached.
- The timetable is fixed: there is no real-time data, and only the seven days above are available.

## Credits

Built by Anas Bergui and [Eliot Gugler](https://github.com/AxiZoo) for the EPFL course *CS-108, Practice of object-oriented
programming* (spring 2025). The authors of each class are given in its Javadoc. The project design,
the timetable files and part of the test suite come from the course. The REST API, the embedded map,
the dark theme and the Docker image were added afterwards.

If you are taking CS-108, please do not copy this code: EPFL's plagiarism rules apply.
