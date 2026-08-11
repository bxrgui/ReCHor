package ch.epfl.rechor.api;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

/**
 * Ajoute les en-têtes CORS nécessaires pour accepter les requêtes depuis n'importe quelle
 * origine (à restreindre à l'URL du portfolio une fois connue, en remplaçant "*" par cette
 * origine précise) et répond directement aux requêtes de pré-vol OPTIONS.
 */
final class CorsFilter extends Filter {
    @Override
    public String description() {
        return "Ajoute les en-têtes CORS";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        chain.doFilter(exchange);
    }
}
