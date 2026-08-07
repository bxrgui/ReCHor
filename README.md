# ReCHor — Multi-Criteria Public Transport Route Planner

ReCHor is a multi-objective route planning system developed as part of EPFL CS-108.

It computes Pareto-optimal journeys across Swiss public transport timetable data (offline), optimizing departure time, arrival time and number of transfers.

## Key Features

- Multi-criteria Pareto-optimal search
- Time-dependent routing engine
- Offline dataset processing (no API calls)
- Modular object-oriented architecture
- iCalendar export
- Map visualization support

## Algorithmic Perspective

The routing engine computes Pareto-optimal journeys under multiple constraints.
A journey is retained only if it is not dominated across all optimization criteria.

This project explores multi-objective optimization and decision-making systems over time-dependent graphs.

## Technologies

- Java
- Object-Oriented Programming
- Data Structures
- Algorithm Design
- Unit Testing

## Collaboration

Developed in collaboration with a teammate as part of EPFL coursework.
This repository contains a cleaned academic version for portfolio purposes.

## Build & Run

Requires JDK 21.

**With Maven** (recommended):
```bash
mvn compile
mvn javafx:run
mvn test
```

**Without Maven** (manual, requires the JavaFX 21 SDK jars on your machine):
```bash
javac -d out --release 21 --module-path <path-to-javafx-jars> \
    --add-modules javafx.controls,javafx.graphics \
    $(find src -name "*.java")

java --module-path out:<path-to-javafx-jars> \
    --add-modules javafx.controls,javafx.graphics \
    -m ch.epfl.rechor/ch.epfl.rechor.gui.Main
```

Note: the app loads its stylesheets and icons from the `resources/` folder using
a path relative to the working directory, so run these commands from the
project root.
