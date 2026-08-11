package ch.epfl.rechor.api;

import ch.epfl.rechor.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;

/** GET /api/health : simple vérification que le serveur répond. */
final class HealthHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            ApiServer.sendError(exchange, 405, "Méthode non autorisée");
            return;
        }
        ApiServer.sendJson(exchange, 200, new Json.JObject(Map.of("status", new Json.JString("ok"))));
    }
}
