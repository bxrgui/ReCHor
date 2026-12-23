package ch.epfl.rechor.api;

import ch.epfl.rechor.Json;
import ch.epfl.rechor.StopIndex;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** GET /api/stops/autocomplete?q=...&max=... : réutilise directement StopIndex.stopsMatching. */
final class StopsAutocompleteHandler implements HttpHandler {
    private final StopIndex stopIndex;

    StopsAutocompleteHandler(StopIndex stopIndex) {
        this.stopIndex = stopIndex;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            ApiServer.sendError(exchange, 405, "Méthode non autorisée");
            return;
        }

        Map<String, String> params = ApiServer.queryParams(exchange.getRequestURI());
        String q = params.get("q");
        if (q == null || q.isBlank()) {
            ApiServer.sendError(exchange, 400, "Paramètre requis manquant : q");
            return;
        }

        int max = 20;
        if (params.containsKey("max")) {
            try {
                max = Integer.parseInt(params.get("max"));
            } catch (NumberFormatException e) {
                ApiServer.sendError(exchange, 400, "Paramètre 'max' invalide");
                return;
            }
        }

        if (max < 0) {
            ApiServer.sendError(exchange, 400, "Paramètre 'max' invalide");
            return;
        }

        List<String> results = stopIndex.stopsMatching(q, max);
        ApiServer.sendJson(exchange, 200,
                new Json.JArray(results.stream().map(Json.JString::new).map(j -> (Json) j).toList()));
    }
}
