package ch.epfl.rechor.api;

import ch.epfl.rechor.Json;
import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Petite API REST enveloppant le code métier de ReCHor (Router, FileTimeTable, StopIndex,
 * JourneyExtractor, JourneyIcalConverter, JourneyGeoJsonConverter) pour l'exposer en HTTP/JSON.
 * <p>
 * N'appartient pas au module JPMS "ReCHor" (pas de module-info.java ici) : ce code tourne en
 * classpath (module non nommé) et lit les paquetages exportés du module ReCHor via
 * {@code --add-modules ReCHor}, ce qui permet de le garder dans un dossier totalement séparé
 * sans toucher au module-info.java existant. Voir api/README.md pour les commandes de
 * compilation et de lancement.
 *
 * @author Anas Bergui
 */
public final class ApiServer {

    /**
     * Point d'entrée : lance le serveur HTTP.
     * <p>
     * Le port d'écoute est déterminé, par ordre de priorité : l'argument de ligne de commande,
     * la variable d'environnement {@code PORT} (utilisée par des hébergeurs comme Railway pour
     * imposer leur propre port), puis 8081 par défaut.
     *
     * @param args argument optionnel : le port d'écoute
     */
    public static void main(String[] args) throws IOException {
        int port;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        } else {
            String envPort = System.getenv("PORT");
            port = (envPort != null && !envPort.isBlank()) ? Integer.parseInt(envPort) : 8081;
        }

        System.out.println("Chargement de l'horaire (timetable/)...");
        TimeTable timeTable = FileTimeTable.in(Path.of("timetable"));

        List<String> stationNames = new ArrayList<>();
        Map<String, String> alternateNames = new HashMap<>();
        for (int i = 0; i < timeTable.stations().size(); i++) {
            stationNames.add(timeTable.stations().name(i));
        }
        for (int i = 0; i < timeTable.stationAliases().size(); i++) {
            alternateNames.put(timeTable.stationAliases().alias(i), timeTable.stationAliases().stationName(i));
        }
        StopIndex stopIndex = new StopIndex(stationNames, alternateNames);
        Router router = new Router(timeTable);
        JourneyStore journeyStore = new JourneyStore();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        server.createContext("/api/health", new HealthHandler())
                .getFilters().add(new CorsFilter());
        server.createContext("/api/stops/autocomplete", new StopsAutocompleteHandler(stopIndex))
                .getFilters().add(new CorsFilter());
        server.createContext("/api/journeys", new JourneysHandler(timeTable, router, journeyStore))
                .getFilters().add(new CorsFilter());

        server.start();
        System.out.println("ReCHor API démarrée sur http://localhost:" + port);
        System.out.println("  GET /api/health");
        System.out.println("  GET /api/stops/autocomplete?q=...");
        System.out.println("  GET /api/journeys?from=...&to=...&date=...&time=...");
        System.out.println("  GET /api/journeys/{id}/ical");
        System.out.println("  GET /api/journeys/{id}/geojson");
    }

    /**
     * Trouve l'identifiant de la station correspondant au nom donné (recherche linéaire, comme
     * dans Main.java côté GUI — dupliquée ici plutôt que partagée pour ne pas dépendre du
     * paquetage gui depuis l'API).
     *
     * @return l'identifiant, ou -1 si aucune station ne porte ce nom
     */
    static int stationId(TimeTable timeTable, String name) {
        var stations = timeTable.stations();
        for (int i = 0; i < stations.size(); i++) {
            if (stations.name(i).equals(name)) return i;
        }
        return -1;
    }

    /** Découpe la chaîne de requête d'une URI en une table clé/valeur, en décodant les valeurs. */
    static Map<String, String> queryParams(URI uri) {
        Map<String, String> params = new LinkedHashMap<>();
        String query = uri.getRawQuery();
        if (query == null || query.isBlank()) return params;
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            params.put(
                    URLDecoder.decode(key, StandardCharsets.UTF_8),
                    URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return params;
    }

    static void sendJson(HttpExchange exchange, int status, Json body) throws IOException {
        byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static void sendText(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, new Json.JObject(Map.of("error", new Json.JString(message))));
    }

    private ApiServer() {
    }
}
