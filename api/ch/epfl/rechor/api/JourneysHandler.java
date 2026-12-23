package ch.epfl.rechor.api;

import ch.epfl.rechor.Json;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.TimeTable;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Gère les trois routes sous /api/journeys :
 * <ul>
 *   <li>GET /api/journeys?from=...&to=...&date=...&time=... — recherche (Router + JourneyExtractor)</li>
 *   <li>GET /api/journeys/{id}/ical — export iCalendar (JourneyIcalConverter)</li>
 *   <li>GET /api/journeys/{id}/geojson — export GeoJSON du tracé (JourneyGeoJsonConverter)</li>
 * </ul>
 * Un seul HttpContext ("/api/journeys") est enregistré côté serveur ; cette classe distingue
 * les deux formes en inspectant le reste du chemin, com.sun.net.httpserver ne fournissant pas
 * de routing par motif de chemin (contrairement à un framework comme Javalin).
 */
final class JourneysHandler implements HttpHandler {
    private final TimeTable timeTable;
    private final Router router;
    private final JourneyStore journeyStore;
    /** Un profil pèse une dizaine de Mo : on ne garde que les plus récemment utilisés. */
    private static final int MAX_CACHED_PROFILES = 8;
    private final Map<String, Profile> profileCache =
            Collections.synchronizedMap(new LruCache<>(MAX_CACHED_PROFILES));

    JourneysHandler(TimeTable timeTable, Router router, JourneyStore journeyStore) {
        this.timeTable = timeTable;
        this.router = router;
        this.journeyStore = journeyStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            ApiServer.sendError(exchange, 405, "Méthode non autorisée");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String remainder = path.substring("/api/journeys".length());

        if (remainder.isEmpty() || remainder.equals("/")) {
            handleSearch(exchange);
            return;
        }

        String[] parts = remainder.substring(1).split("/");
        if (parts.length == 2 && (parts[1].equals("ical") || parts[1].equals("geojson"))) {
            handleExport(exchange, parts[0], parts[1]);
        } else {
            ApiServer.sendError(exchange, 404, "Route inconnue : " + path);
        }
    }

    private void handleSearch(HttpExchange exchange) throws IOException {
        Map<String, String> params = ApiServer.queryParams(exchange.getRequestURI());
        String from = params.get("from");
        String to = params.get("to");
        String dateParam = params.get("date");
        String timeParam = params.get("time");

        if (from == null || from.isBlank() || to == null || to.isBlank() || dateParam == null || dateParam.isBlank()) {
            ApiServer.sendError(exchange, 400, "Paramètres requis manquants : from, to, date");
            return;
        }

        int depStationId = ApiServer.stationId(timeTable, from);
        if (depStationId < 0) {
            ApiServer.sendError(exchange, 400, "Gare de départ inconnue : " + from);
            return;
        }
        int arrStationId = ApiServer.stationId(timeTable, to);
        if (arrStationId < 0) {
            ApiServer.sendError(exchange, 400, "Gare d'arrivée inconnue : " + to);
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateParam);
        } catch (DateTimeParseException e) {
            ApiServer.sendError(exchange, 400, "Date invalide (attendu AAAA-MM-JJ) : " + dateParam);
            return;
        }

        LocalTime time = LocalTime.MIN;
        if (timeParam != null && !timeParam.isBlank()) {
            try {
                time = LocalTime.parse(timeParam);
            } catch (DateTimeParseException e) {
                ApiServer.sendError(exchange, 400, "Heure invalide (attendu HH:mm) : " + timeParam);
                return;
            }
        }

        String cacheKey = date + "_" + arrStationId;
        Profile profile;
        try {
            // Calcul hors du verrou de la table, pour ne pas bloquer les recherches déjà en cache
            profile = profileCache.get(cacheKey);
            if (profile == null) {
                profile = router.profile(date, arrStationId);
                profileCache.put(cacheKey, profile);
            }
        } catch (UncheckedIOException e) {
            ApiServer.sendError(exchange, 404, "Aucun horaire disponible pour le " + date);
            return;
        }

        List<Journey> journeys;
        try {
            journeys = JourneyExtractor.journeys(profile, depStationId);
        } catch (Exception e) {
            ApiServer.sendError(exchange, 500, "Erreur lors du calcul des voyages : " + e.getMessage());
            return;
        }

        LocalTime minDepTime = time;
        List<Json> journeysJson = journeys.stream()
                .filter(j -> !j.depTime().toLocalTime().isBefore(minDepTime))
                .<Json>map(j -> JourneyJson.toJson(journeyStore.put(j), j))
                .toList();

        ApiServer.sendJson(exchange, 200, new Json.JArray(journeysJson));
    }

    private void handleExport(HttpExchange exchange, String journeyId, String format) throws IOException {
        var journey = journeyStore.get(journeyId);
        if (journey.isEmpty()) {
            ApiServer.sendError(exchange, 404,
                    "Voyage inconnu : " + journeyId
                            + " (les identifiants sont propres à une recherche donnée et ne sont pas persistés)");
            return;
        }

        if (format.equals("ical")) {
            ApiServer.sendText(exchange, 200, "text/calendar", JourneyIcalConverter.toIcalendar(journey.get()));
        } else {
            ApiServer.sendText(exchange, 200, "application/geo+json", JourneyGeoJsonConverter.toGeoJson(journey.get()));
        }
    }
}
