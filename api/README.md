# ReCHor API

API REST minimaliste enveloppant le code métier de ReCHor (`Router`, `FileTimeTable`,
`StopIndex`, `JourneyExtractor`, `JourneyIcalConverter`, `JourneyGeoJsonConverter`) pour
l'exposer en HTTP/JSON, sans aucune dépendance supplémentaire (`com.sun.net.httpserver`,
inclus dans le JDK).

Ce dossier n'est **pas** intégré au module JPMS `ReCHor` (pas de `module-info.java` ici,
volontairement, pour ne pas toucher à `src/module-info.java`) : il est compilé comme du code
classpath classique (module non nommé) qui lit les paquetages exportés du module `ReCHor` via
`--add-modules ReCHor`.

## Endpoints

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/health` | Vérification que le serveur répond |
| GET | `/api/stops/autocomplete?q=...&max=...` | Auto-complétion de noms de gares (`StopIndex`) |
| GET | `/api/journeys?from=...&to=...&date=AAAA-MM-JJ&time=HH:mm` | Recherche de voyages (`Router` + `JourneyExtractor`), `time` est optionnel et filtre les voyages partant à partir de cette heure |
| GET | `/api/journeys/{id}/ical` | Export iCalendar du voyage (`JourneyIcalConverter`) |
| GET | `/api/journeys/{id}/geojson` | Export GeoJSON du tracé (`JourneyGeoJsonConverter`) |

Les identifiants de voyage renvoyés par `/api/journeys` sont générés en mémoire pour la durée
de vie du serveur (pas de persistance) : ils ne sont valables que pour récupérer l'export d'un
voyage obtenu lors d'une recherche précédente sur cette même instance.

CORS est ouvert à toute origine (`Access-Control-Allow-Origin: *`) — à restreindre à l'URL du
portfolio une fois connue, en modifiant `CorsFilter.java`.

## Compiler et lancer

Depuis la racine du projet (le dossier contenant `pom.xml` et `timetable/`), après avoir
compilé le module principal (`mvn compile`) :

```bash
# Windows (adapter le chemin du JDK 21+ et du dépôt .m2 si nécessaire)
JDK="<chemin-vers-un-JDK-21-ou-plus>\bin"
MP="target\classes;<repo-.m2>\org\openjfx\javafx-base\21.0.2\javafx-base-21.0.2-win.jar;<repo-.m2>\org\openjfx\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar;<repo-.m2>\org\openjfx\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar;<repo-.m2>\org\openjfx\javafx-media\21.0.2\javafx-media-21.0.2-win.jar;<repo-.m2>\org\openjfx\javafx-web\21.0.2\javafx-web-21.0.2-win.jar"

"$JDK/javac" -d target/api-classes --release 21 --module-path "$MP" --add-modules ReCHor,jdk.httpserver $(find api -name "*.java")
"$JDK/java" --module-path "$MP" --add-modules ReCHor,jdk.httpserver -cp "target/api-classes;target/classes" ch.epfl.rechor.api.ApiServer 8081
```

Sur macOS/Linux, remplacer les `;` du classpath/module-path par `:`.

Le module `ReCHor` déclare `requires javafx.controls` et `requires javafx.web` (pour la partie
GUI, inchangée) : ces jars doivent donc être présents sur le `--module-path` pour que la
résolution de modules aboutisse, même si l'API elle-même ne les utilise pas. C'est le seul
coût de garder l'API dans un dossier séparé plutôt que d'éclater `ReCHor` en plusieurs
modules — ce qui aurait nécessité de modifier `src/module-info.java`.

Le port est optionnel en argument (`8081` par défaut).

## Exemple

```bash
curl "http://localhost:8081/api/journeys?from=Lausanne&to=Z%C3%BCrich%20HB&date=2025-05-20&time=08:00"
```
