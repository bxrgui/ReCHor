package ch.epfl.rechor.api;

import ch.epfl.rechor.journey.Journey;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registre en mémoire des voyages renvoyés par une recherche, associés à un identifiant
 * unique afin de pouvoir les retrouver ensuite pour l'export iCalendar/GeoJSON.
 * <p>
 * Le code métier (Router, JourneyExtractor) ne connaît pas la notion d'identifiant de
 * voyage : celle-ci n'a de sens que côté API, pour permettre des appels HTTP successifs
 * (recherche, puis export) sur un même résultat.
 */
final class JourneyStore {
    private final ConcurrentHashMap<String, Journey> journeysById = new ConcurrentHashMap<>();

    String put(Journey journey) {
        String id = UUID.randomUUID().toString();
        journeysById.put(id, journey);
        return id;
    }

    Optional<Journey> get(String id) {
        return Optional.ofNullable(journeysById.get(id));
    }
}
